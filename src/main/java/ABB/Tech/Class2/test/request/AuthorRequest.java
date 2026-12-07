package ABB.Tech.Class2.test.request;

import ABB.Tech.Class2.test.enums.ValidationMessage;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AuthorRequest (
        @NotBlank(message = ValidationMessage.Keys.REQUIRED)
        @Size(min = 2, max = 50 , message = ValidationMessage.Keys.SIZE_RANGE)
        String name,

        @NotBlank(message = ValidationMessage.Keys.REQUIRED)
        @Size(max = 50, message = ValidationMessage.Keys.SIZE_MAX)
        String surname,

        @Size(max = 50, message = ValidationMessage.Keys.SIZE_MAX)
        String country
) {
}
