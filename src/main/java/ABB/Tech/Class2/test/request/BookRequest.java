package ABB.Tech.Class2.test.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record BookRequest(
        String title,
        @NotNull
        @DecimalMin(value = "0.00", message = "Price must be greater than or equal to 0")
        @Digits(fraction = 2, integer = 0, message = "Price must have two digits after the decimal point")
        @Positive(message = "Price must be greater than 0")
        BigDecimal price,
        Integer pageCount
) {
}
