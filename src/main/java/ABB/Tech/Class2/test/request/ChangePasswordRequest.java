package ABB.Tech.Class2.test.request;

import ABB.Tech.Class2.test.enums.ValidationMessage;
import ABB.Tech.Class2.test.validation.StrongPassword;
import jakarta.validation.constraints.NotBlank;

public record ChangePasswordRequest(
        @NotBlank(message = ValidationMessage.Keys.REQUIRED)
        String oldPassword,
        @NotBlank(message = ValidationMessage.Keys.REQUIRED)
        @StrongPassword
        String newPassword
) {

    @Override
    public String toString() {
        return "ChangePasswordRequest[oldPassword=***, newPassword=***]";
    }
}