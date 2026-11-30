package ABB.Tech.Class2.test.request;

import java.math.BigDecimal;

public record EmployeeRequest (
        String name,
        String surname,
        BigDecimal salary,
        Long departmentId

) {
}
