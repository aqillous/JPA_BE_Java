package ABB.Tech.Class2.test.request;

import ABB.Tech.Class2.test.enums.ValidationMessage;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record BookRequest(
        @NotBlank(message = ValidationMessage.Keys.REQUIRED)
        @Size(max = 150 , message = ValidationMessage.Keys.SIZE_MAX)
        String title,

        @NotNull(message = ValidationMessage.Keys.REQUIRED)
        @DecimalMin(value = "0.00", message = ValidationMessage.Keys.MIN)
        @Digits(fraction = 2, integer = 0, message = ValidationMessage.Keys.DIGITS)
        @Positive(message = ValidationMessage.Keys.POSITIVE)
        BigDecimal price,

        @NotNull(message = ValidationMessage.Keys.REQUIRED)
        @Positive(message = ValidationMessage.Keys.POSITIVE)
        Integer pageCount
) {
}
