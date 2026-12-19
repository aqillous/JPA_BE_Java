package ABB.Tech.Class2.test.request;

import ABB.Tech.Class2.test.enums.ValidationMessage;
import jakarta.validation.constraints.NotBlank;

public record RefreshRequest(
        @NotBlank(message = ValidationMessage.Keys.REQUIRED)
        String refreshToken
) {

    @Override
    public String toString() {
        return "RefreshRequest[refreshToken=***]";
    }
}