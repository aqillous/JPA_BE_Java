package ABB.Tech.Class2.test.security.jwt;

import ABB.Tech.Class2.test.entity.Account;
import ABB.Tech.Class2.test.enums.TokenType;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.persistence.Table;
import org.antlr.v4.runtime.Token;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.sql.Date;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
public class JwtService {

    private final JwtProperties props;
    private final SecretKey key;

    public JwtService(JwtProperties props) {
        this.props = props;
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(props.secret()));
    }

    public IssuedToken generate(Account account , TokenType type ,String sessionId){
        Instant now = Instant.now();
        Duration ttl = type == TokenType.ACCESS ? props.accessTokenTtl() : props.refreshTokenTtl();
        Instant expiresAt = now.plus(ttl);
        String jti = UUID.randomUUID().toString();

        JwtBuilder builder = io.jsonwebtoken.Jwts.builder()
                .issuer(props.issuer())
                .subject(account.getUsername())
                .id(jti)
                .claim("sid" , sessionId)
                .claim("type" , type.name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt));

        if (type == TokenType.ACCESS){
            builder.claim("roles" , account.getRole().name());
        }
        String value = builder.signWith(key).compact();
        return new IssuedToken(value , jti , type , now , expiresAt);
    }

    public Claims parse(String token){
        return Jwts.parser()
                .verifyWith(key)
                .requireIssuer(props.issuer())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

}
