package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.Account;
import ABB.Tech.Class2.test.entity.AuthToken;
import ABB.Tech.Class2.test.enums.TokenType;
import ABB.Tech.Class2.test.repository.AuthTokenRepository;
import ABB.Tech.Class2.test.response.AuthResponse;
import ABB.Tech.Class2.test.security.jwt.IssuedToken;
import ABB.Tech.Class2.test.security.jwt.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TokenServiceImpl implements TokenService {

    private static final String BEARER = "Bearer";

    private final JwtService jwtService;
    private final AuthTokenRepository authTokenRepository;

    @Override
    @Transactional
    public AuthResponse issuePair(Account account , String sessionId){

        IssuedToken access = jwtService.generate(account, TokenType.ACCESS, sessionId);
        IssuedToken refresh = jwtService.generate(account , TokenType.REFRESH , sessionId);

        authTokenRepository.saveAll(List.of(
                toEntity(account, sessionId, access),
                toEntity(account, sessionId, refresh)));

        return new AuthResponse(
                BEARER,
                access.value(), seconds(access),
                refresh.value(), seconds(refresh));
    }

    private AuthToken toEntity(Account account, String sessionId, IssuedToken token) {
        return AuthToken.builder()
                .jti(token.jti())
                .sessionId(sessionId)
                .tokenType(token.type())
                .account(account)
                .issuedAt(token.issuedAt())
                .expiresAt(token.expiresAt())
                .build();
    }

    private long seconds(IssuedToken token) {
        return Duration.between(token.issuedAt(), token.expiresAt()).getSeconds();
    }


}
