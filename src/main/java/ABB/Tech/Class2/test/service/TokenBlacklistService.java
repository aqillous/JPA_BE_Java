package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.AuthToken;
import ABB.Tech.Class2.test.enums.RevokeReason;

public interface TokenBlacklistService {

    void blacklist(AuthToken token , RevokeReason reason);
    void revokeSession(String sessionId, RevokeReason reason);
    void revokeAll(Long accountId , RevokeReason reason);
    boolean isBlacklisted(String jti);
}
