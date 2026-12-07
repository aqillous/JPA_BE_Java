package ABB.Tech.Class2.test.request;

import ABB.Tech.Class2.test.enums.ValidationMessage;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record EmployeeRequest (

        @NotBlank(message = ValidationMessage.Keys.REQUIRED)
        @Size(max = 50, message = ValidationMessage.Keys.SIZE_MAX)
        String name,

        @NotBlank(message = ValidationMessage.Keys.REQUIRED)
        @Size(max = 50, message = ValidationMessage.Keys.SIZE_MAX)
        String surname,

        @NotNull(message = ValidationMessage.Keys.REQUIRED)
        @PositiveOrZero(message = ValidationMessage.Keys.NOT_NEGATIVE)
        @Digits(fraction = 2, integer = 8, message = ValidationMessage.Keys.DIGITS)
        BigDecimal salary,

        @NotNull(message = ValidationMessage.Keys.REQUIRED)
        Long departmentId

) {
}
