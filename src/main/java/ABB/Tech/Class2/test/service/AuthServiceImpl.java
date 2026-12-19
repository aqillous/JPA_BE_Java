package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.Account;
import ABB.Tech.Class2.test.entity.AuthToken;
import ABB.Tech.Class2.test.enums.ErrorCode;
import ABB.Tech.Class2.test.enums.RevokeReason;
import ABB.Tech.Class2.test.enums.Role;
import ABB.Tech.Class2.test.enums.TokenType;
import ABB.Tech.Class2.test.exception.*;
import ABB.Tech.Class2.test.mapper.AccountMapper;
import ABB.Tech.Class2.test.repository.AccountRepository;
import ABB.Tech.Class2.test.repository.AuthTokenRepository;
import ABB.Tech.Class2.test.repository.TokenBlacklistRepository;
import ABB.Tech.Class2.test.request.ChangePasswordRequest;
import ABB.Tech.Class2.test.request.LoginRequest;
import ABB.Tech.Class2.test.request.RefreshRequest;
import ABB.Tech.Class2.test.request.RegisterRequest;
import ABB.Tech.Class2.test.response.AccountResponse;
import ABB.Tech.Class2.test.response.AuthResponse;
import ABB.Tech.Class2.test.response.SessionResponse;
import ABB.Tech.Class2.test.security.AuthPrincipal;
import ABB.Tech.Class2.test.security.jwt.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AccountRepository accountRepository;
    private final AuthTokenRepository authTokenRepository;
    private final TokenBlacklistRepository blacklistRepository;
    private final AccountMapper accountMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final TokenService tokenService;
    private final TokenBlacklistService blacklistService;

    @Override
    @Transactional
    public AccountResponse register(RegisterRequest request) {
        String email = request.email().toLowerCase(Locale.ROOT);
        if (accountRepository.existsByUsername(request.username())) {
            throw new AlreadyExistsException(ErrorCode.ACCOUNT_USERNAME_EXISTS, request.username());
        }
        if (accountRepository.existsByEmail(email)) {
            throw new AlreadyExistsException(ErrorCode.ACCOUNT_EMAIL_EXISTS, email);
        }

        Account saved = accountRepository.save(Account.builder()
                .username(request.username())
                .email(email)
                .password(passwordEncoder.encode(request.password()))
                .role(Role.USER)
                .build());

        return accountMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.login(), request.password()));

        Account account = accountRepository
                .findByUsernameOrEmail(request.login(), request.login().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new UnauthorizedException(ErrorCode.AUTH_BAD_CREDENTIALS));

        return tokenService.issuePair(account, UUID.randomUUID().toString());   // new session id
    }

    @Override
    @Transactional(noRollbackFor = UnauthorizedException.class)
    public AuthResponse refresh(RefreshRequest request) {
        Claims claims;
        try {
            claims = jwtService.parse(request.refreshToken());
        } catch (ExpiredJwtException e) {
            throw new UnauthorizedException(ErrorCode.AUTH_TOKEN_EXPIRED);
        } catch (JwtException | IllegalArgumentException e) {
            throw new UnauthorizedException(ErrorCode.AUTH_TOKEN_INVALID);
        }

        if (!TokenType.REFRESH.name().equals(claims.get("type", String.class))) {
            throw new UnauthorizedException(ErrorCode.AUTH_TOKEN_TYPE_MISMATCH);
        }

        Account account = accountRepository.findByUsername(claims.getSubject())
                .orElseThrow(() -> new UnauthorizedException(ErrorCode.AUTH_TOKEN_INVALID));

        String jti = claims.getId();
        String sid = claims.get("sid", String.class);

        var blacklisted = blacklistRepository.findByJti(jti);
        if (blacklisted.isPresent()) {
            if (blacklisted.get().getReason() == RevokeReason.REFRESH_ROTATION) {
                blacklistService.revokeAll(account.getId(), RevokeReason.REFRESH_REUSE_DETECTED);
                throw new UnauthorizedException(ErrorCode.AUTH_REFRESH_REUSED);
            }
            throw new UnauthorizedException(ErrorCode.AUTH_TOKEN_REVOKED);
        }

        if (!account.isEnabled()) {
            throw new ForbiddenException(ErrorCode.AUTH_ACCOUNT_DISABLED);
        }

        blacklistService.revokeSession(sid, RevokeReason.REFRESH_ROTATION);
        return tokenService.issuePair(account, sid);
    }

    @Override
    @Transactional
    public void logout(AuthPrincipal principal) {
        blacklistService.revokeSession(principal.sid(), RevokeReason.LOGOUT);
    }

    @Override
    @Transactional
    public void logoutAll(AuthPrincipal principal) {
        blacklistService.revokeAll(principal.accountId(), RevokeReason.LOGOUT_ALL);
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse me(AuthPrincipal principal) {
        return accountMapper.toResponse(findAccount(principal.accountId()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SessionResponse> sessions(AuthPrincipal principal) {
        return authTokenRepository
                .findActive(principal.accountId(), TokenType.REFRESH, Instant.now())
                .stream()
                .map(t -> new SessionResponse(
                        t.getSessionId(),
                        t.getIssuedAt(),
                        t.getExpiresAt(),
                        t.getSessionId().equals(principal.sid())))
                .toList();
    }

    @Override
    @Transactional
    public void revokeSession(AuthPrincipal principal, String sessionId) {
        List<AuthToken> tokens = authTokenRepository.findAllBySessionIdAndRevokedFalse(sessionId);
        boolean mine = !tokens.isEmpty()
                && tokens.stream().allMatch(t -> t.getAccount().getId().equals(principal.accountId()));
        if (!mine) {
            throw new NotFoundException(ErrorCode.SESSION_NOT_FOUND, sessionId);
        }
        blacklistService.revokeSession(sessionId, RevokeReason.SESSION_REVOKED);
    }

    @Override
    @Transactional
    public void changePassword(AuthPrincipal principal, ChangePasswordRequest request) {
        Account account = findAccount(principal.accountId());

        if (!passwordEncoder.matches(request.oldPassword(), account.getPassword())) {
            throw new BusinessException(ErrorCode.AUTH_OLD_PASSWORD_WRONG);
        }
        if (passwordEncoder.matches(request.newPassword(), account.getPassword())) {
            throw new BusinessException(ErrorCode.AUTH_PASSWORD_SAME);
        }

        account.setPassword(passwordEncoder.encode(request.newPassword()));
        account.setPasswordChangedAt(Instant.now());
        accountRepository.save(account);

        blacklistService.revokeAll(account.getId(), RevokeReason.PASSWORD_CHANGED);
    }

    private Account findAccount(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(ErrorCode.ACCOUNT_NOT_FOUND, id));
    }
}