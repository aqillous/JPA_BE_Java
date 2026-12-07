package ABB.Tech.Class2.test.request;

import ABB.Tech.Class2.test.enums.ValidationMessage;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record PassportRequest(

        @NotBlank(message = ValidationMessage.Keys.REQUIRED)
        @Pattern(regexp = "^[A-Z]{2}\\d{7}$", message = ValidationMessage.Keys.SERIAL_NUMBER_PATTERN)
        String serialNumber,

        @NotNull(message = ValidationMessage.Keys.REQUIRED)
        @PastOrPresent(message = ValidationMessage.Keys.PAST_OR_PRESENT)
        LocalDate issueDate,

        @NotBlank(message = ValidationMessage.Keys.REQUIRED)
        @Size(max = 150, message = ValidationMessage.Keys.SIZE_MAX)
        String country
) {
}
