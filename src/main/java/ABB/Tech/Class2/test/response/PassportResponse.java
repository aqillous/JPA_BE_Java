package ABB.Tech.Class2.test.response;

import java.time.LocalDate;

public record PassportResponse(
        Long id,
        String serialNumber,
        LocalDate issueDate,
        String country,
        Long userId
) {
}
