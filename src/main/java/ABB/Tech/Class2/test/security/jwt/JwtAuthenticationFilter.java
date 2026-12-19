package ABB.Tech.Class2.test.security.jwt;

import ABB.Tech.Class2.test.entity.Account;
import ABB.Tech.Class2.test.enums.ErrorCode;
import ABB.Tech.Class2.test.enums.TokenType;
import ABB.Tech.Class2.test.exception.BaseException;
import ABB.Tech.Class2.test.exception.ForbiddenException;
import ABB.Tech.Class2.test.exception.UnauthorizedException;
import ABB.Tech.Class2.test.repository.AccountRepository;
import ABB.Tech.Class2.test.security.AuthPrincipal;
import ABB.Tech.Class2.test.service.TokenBlacklistService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;
import java.util.List;
import java.util.Set;

@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER = "Bearer ";
    private static final Set<String> SKIP = Set.of("/auth/register", "/auth/login", "/auth/refresh");

    private final JwtService jwtService;
    private final AccountRepository accountRepository;
    private final TokenBlacklistService blacklistService;
    private final HandlerExceptionResolver resolver;

    public JwtAuthenticationFilter(JwtService jwtService,
                                   AccountRepository accountRepository,
                                   TokenBlacklistService blacklistService,
                                   @Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) {
        this.jwtService = jwtService;
        this.accountRepository = accountRepository;
        this.blacklistService = blacklistService;
        this.resolver = resolver;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return SKIP.contains(path);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        // 1. Bearer header present? if not, do nothing: the entry point answers 401 for protected URLs
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith(BEARER)) {
            chain.doFilter(request, response);
            return;
        }

        try {
            // 2 + 3. signature, issuer, expiry
            Claims claims = jwtService.parse(header.substring(BEARER.length()));

            // 4. must be an ACCESS token
            if (!TokenType.ACCESS.name().equals(claims.get("type", String.class))) {
                throw new UnauthorizedException(ErrorCode.AUTH_TOKEN_TYPE_MISMATCH);
            }

            // 5. jti must not be in the blacklist table (one indexed DB query)
            if (blacklistService.isBlacklisted(claims.getId())) {
                throw new UnauthorizedException(ErrorCode.AUTH_TOKEN_REVOKED);
            }

            // 6. account exists and is enabled; the role is read from the database
            Account account = accountRepository.findByUsername(claims.getSubject())
                    .orElseThrow(() -> new UnauthorizedException(ErrorCode.AUTH_TOKEN_INVALID));
            if (!account.isEnabled()) {
                throw new ForbiddenException(ErrorCode.AUTH_ACCOUNT_DISABLED);
            }

            // 7. tell Spring Security who the user is
            AuthPrincipal principal = new AuthPrincipal(
                    account.getId(), account.getUsername(), account.getRole(),
                    claims.getId(), claims.get("sid", String.class));

            var authentication = UsernamePasswordAuthenticationToken.authenticated(
                    principal, null,
                    List.of(new SimpleGrantedAuthority(account.getRole().authority())));

            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);

            MDC.put("username", account.getUsername());

        } catch (ExpiredJwtException e) {
            fail(request, response, new UnauthorizedException(ErrorCode.AUTH_TOKEN_EXPIRED));
            return;
        } catch (JwtException | IllegalArgumentException e) {
            fail(request, response, new UnauthorizedException(ErrorCode.AUTH_TOKEN_INVALID));
            return;
        } catch (BaseException e) {
            fail(request, response, e);
            return;
        }

        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove("username");
        }
    }

    private void fail(HttpServletRequest request, HttpServletResponse response, Exception ex) {
        SecurityContextHolder.clearContext();
        resolver.resolveException(request, response, null, ex);
    }
}