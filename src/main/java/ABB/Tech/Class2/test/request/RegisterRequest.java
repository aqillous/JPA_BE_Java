package ABB.Tech.Class2.test.request;

import ABB.Tech.Class2.test.enums.ValidationMessage;
import ABB.Tech.Class2.test.validation.StrongPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

        @NotBlank(message = ValidationMessage.Keys.REQUIRED)
        @Size(min = 3, max = 50, message = ValidationMessage.Keys.SIZE_RANGE)
        @Pattern(regexp = "^[A-Za-z0-9._]+$", message = ValidationMessage.Keys.USERNAME_PATTERN)
        String username,

        @NotBlank(message = ValidationMessage.Keys.REQUIRED)
        @Email(message = ValidationMessage.Keys.EMAIL)
        @Size(max = 100, message = ValidationMessage.Keys.SIZE_MAX)
        String email,

        @NotBlank(message = ValidationMessage.Keys.REQUIRED)
        @StrongPassword
        String password
) {
    @Override
    public String toString() {
        return "RegisterRequest[username=" + username + ", email=" + email + ", password=***]";
    }
}
