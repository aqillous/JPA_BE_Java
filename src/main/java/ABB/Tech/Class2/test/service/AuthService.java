package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.request.RegisterRequest;
import ABB.Tech.Class2.test.response.AccountResponse;

public interface AuthService {
    AccountResponse register(RegisterRequest request);
}
