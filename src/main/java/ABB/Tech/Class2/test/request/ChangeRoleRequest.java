package ABB.Tech.Class2.test.request;

import ABB.Tech.Class2.test.enums.Role;
import ABB.Tech.Class2.test.enums.ValidationMessage;
import jakarta.validation.constraints.NotNull;

public record ChangeRoleRequest(
        @NotNull(message = ValidationMessage.Keys.REQUIRED)
        Role role
) { }