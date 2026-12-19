package ABB.Tech.Class2.test.repository;

import ABB.Tech.Class2.test.entity.TokenBlacklist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface TokenBlacklistRepository extends JpaRepository<TokenBlacklist , Long> {

    boolean existsByJti(String jti);
    Optional<TokenBlacklist> findByJti(String jti);
    long countByAccountId(Long accountId);

    @Modifying
    @Query("delete from TokenBlacklist b where b.expiresAt < :now")
    int deleteExpired(@Param("now") Instant now);

    @Modifying
    @Query(value = """
            insert into token_blacklist (jti, account_id, token_type, reason, expires_at, blacklisted_at)
            values (:jti, :accountId, :tokenType, :reason, :expiresAt, :blacklistedAt)
            on conflict (jti) do nothing
            """, nativeQuery = true)
    int insertIgnore(@Param("jti") String jti,
                     @Param("accountId") Long accountId,
                     @Param("tokenType") String tokenType,
                     @Param("reason") String reason,
                     @Param("expiresAt") Instant expiresAt,
                     @Param("blacklistedAt") Instant blacklistedAt);
}
