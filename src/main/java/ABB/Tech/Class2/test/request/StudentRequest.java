package ABB.Tech.Class2.test.request;

import ABB.Tech.Class2.test.enums.ValidationMessage;
import jakarta.validation.constraints.*;

public record StudentRequest(

        @NotBlank(message = ValidationMessage.Keys.REQUIRED)
        @Size(max = 50, message = ValidationMessage.Keys.SIZE_MAX)
        String name,

        @NotBlank(message = ValidationMessage.Keys.REQUIRED)
        @Size(max = 50, message = ValidationMessage.Keys.SIZE_MAX)
        String surname,

        @NotNull(message = ValidationMessage.Keys.REQUIRED)
        @Positive(message = ValidationMessage.Keys.POSITIVE)
        @Max(value = 100, message = ValidationMessage.Keys.MAX)
        Integer age
) {
}
