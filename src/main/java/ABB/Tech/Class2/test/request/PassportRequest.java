package ABB.Tech.Class2.test.request;

import java.time.LocalDate;

public record PassportRequest(
        String serialNumber,
        LocalDate issueDate,
        String country
) {
}
