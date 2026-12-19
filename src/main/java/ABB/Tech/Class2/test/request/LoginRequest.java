package ABB.Tech.Class2.test.request;

import ABB.Tech.Class2.test.enums.ValidationMessage;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = ValidationMessage.Keys.REQUIRED)
        String login,
        @NotBlank(message = ValidationMessage.Keys.REQUIRED)
        String password
) {

    @Override
    public String toString() {
        return "LoginRequest[login=" + login + ", password=***]";
    }
}