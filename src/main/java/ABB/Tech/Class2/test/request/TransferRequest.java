package ABB.Tech.Class2.test.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record TransferRequest(

        @NotNull
        @Positive
        Long departmentId,

        @NotNull
        @Positive
        BigDecimal raisePercent
) {
}
