package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.request.ChangePasswordRequest;
import ABB.Tech.Class2.test.request.LoginRequest;
import ABB.Tech.Class2.test.request.RefreshRequest;
import ABB.Tech.Class2.test.request.RegisterRequest;
import ABB.Tech.Class2.test.response.AccountResponse;
import ABB.Tech.Class2.test.response.AuthResponse;
import ABB.Tech.Class2.test.response.SessionResponse;
import ABB.Tech.Class2.test.security.AuthPrincipal;

import java.util.List;

public interface AuthService {
    AccountResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refresh(RefreshRequest request);

    void logout(AuthPrincipal principal);

    void logoutAll(AuthPrincipal principal);

    AccountResponse me(AuthPrincipal principal);

    List<SessionResponse> sessions(AuthPrincipal principal);

    void revokeSession(AuthPrincipal principal, String sessionId);

    void changePassword(AuthPrincipal principal, ChangePasswordRequest request);
}