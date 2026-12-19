package ABB.Tech.Class2.test.security;

import ABB.Tech.Class2.test.enums.Role;

public record AuthPrincipal(
        Long accountId,
        String username,
        Role role,
        String jti,
        String sid
) { }
