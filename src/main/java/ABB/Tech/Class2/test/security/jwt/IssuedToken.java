package ABB.Tech.Class2.test.security.jwt;

import ABB.Tech.Class2.test.enums.TokenType;

import java.time.Instant;

public record IssuedToken(
        String value,
        String jti,
        TokenType type,
        Instant issuedAt,
        Instant expiresAt
) {

    @Override
    public String toString() {
        return "IssuedToken{" +
                "value='" + value + '\'' +
                ", jti='" + jti + '\'' +
                ", type=" + type +
                ", issuedAt=" + issuedAt +
                ", expiresAt=" + expiresAt +
                '}';
    }
}
