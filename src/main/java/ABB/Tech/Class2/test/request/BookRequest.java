package ABB.Tech.Class2.test.request;

import java.math.BigDecimal;

public record BookRequest(
        String title,
        BigDecimal price,
        Integer pageCount
) {
}
