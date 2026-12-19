package ABB.Tech.Class2.test.repository;

import ABB.Tech.Class2.test.entity.AuthToken;
import ABB.Tech.Class2.test.enums.TokenType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface AuthTokenRepository extends JpaRepository<AuthToken , Long> {

    Optional<AuthToken> findByJti(String jti);
    List<AuthToken> findAllBySessionIdAndRevokedFalse(String sessionId);
    List<AuthToken> findAllByAccountIdAndRevokedFalse(Long accountId);


    @Query("""
            select t from AuthToken t
            where t.account.id = :accountId
                and t.tokenType = :type
                and t.revoked = false
                and t.expiredAt > :now
            order by t.issuedAt desc
            """)
    List<AuthToken> findActive(@Param("accountId") Long accountId,
                               @Param("type") TokenType type,
                               @Param("now") Instant now);


    @Modifying
    @Query("delete from AuthToken t where t.expiredAt < :now ")
    int deleteExpired(@Param("now") Instant now);
}
