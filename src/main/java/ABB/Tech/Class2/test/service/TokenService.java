package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.Account;
import ABB.Tech.Class2.test.response.AuthResponse;

public interface TokenService {
    AuthResponse issuePair(Account account , String sessionId);
}
