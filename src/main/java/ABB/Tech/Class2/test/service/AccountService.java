package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.enums.Role;
import ABB.Tech.Class2.test.response.AccountResponse;
import ABB.Tech.Class2.test.security.AuthPrincipal;

import java.util.List;

public interface AccountService {
    List<AccountResponse> findAll(Role role);

    AccountResponse changeRole(Long id, Role role, AuthPrincipal admin);

    AccountResponse disable(Long id, AuthPrincipal admin);

    AccountResponse enable(Long id);

    void revokeTokens(Long id);
}