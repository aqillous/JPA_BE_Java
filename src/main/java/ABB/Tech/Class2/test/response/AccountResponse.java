package ABB.Tech.Class2.test.response;

import ABB.Tech.Class2.test.entity.Account;
import ABB.Tech.Class2.test.enums.Role;

import java.time.Instant;

public record AccountResponse (

        Long id,
        String username,
        String email,
        Role role,
        boolean enabled,
        Instant createdAt

) { }
