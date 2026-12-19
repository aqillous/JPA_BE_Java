package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.AuthToken;
import ABB.Tech.Class2.test.enums.RevokeReason;
import ABB.Tech.Class2.test.repository.AuthTokenRepository;
import ABB.Tech.Class2.test.repository.TokenBlacklistRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class TokenBlacklistServiceImpl implements TokenBlacklistService {

    private final AuthTokenRepository authTokenRepository;
    private final TokenBlacklistRepository blacklistRepository;

    @Override
    @Transactional
    public void blacklist(AuthToken token , RevokeReason reason){
        if (token.isRevoked() || blacklistRepository.existsByJti(token.getJti())){
            return;
        }
        Instant now = Instant.now();
        token.setRevoked(true);
        token.setRevokedAt(now);
        token.setRevokeReason(reason);
        authTokenRepository.save(token);

        if (token.getExpiresAt().isAfter(now)){
            int inserted = blacklistRepository.insertIgnore(
                    token.getJti(),
                    token.getAccount().getId(),
                    token.getTokenType().name(),
                    reason.name(),
                    token.getExpiresAt(),
                    now
            );
            if (inserted == 0){
                log.debug("jti {} was already blacklisted by a parallel request", token.getJti());
            }
        }
    }

    @Override
    @Transactional
    public void revokeSession(String sessionId, RevokeReason reason){
        authTokenRepository.findAllBySessionIdAndRevokedFalse(sessionId)
                .forEach(authToken -> blacklist(authToken, reason));
    }

    @Override
    @Transactional
    public void revokeAll(Long accountId , RevokeReason reason){
        authTokenRepository.findAllByAccountIdAndRevokedFalse(accountId)
                .forEach(authToken -> blacklist(authToken, reason));
    }


    @Override
    @Transactional(readOnly = true)
    public boolean isBlacklisted(String jti){
        return blacklistRepository.existsByJti(jti);
    }

}
