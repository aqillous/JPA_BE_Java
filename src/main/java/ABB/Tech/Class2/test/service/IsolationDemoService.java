package ABB.Tech.Class2.test.service;

import java.math.BigDecimal;
import java.util.Map;

public interface IsolationDemoService {
    public Map<String , Object> salaryReport (
            Long departmentId,
            String isolation,
            long delayMs
    );
    Map<String, Object> raiseSalary(
            Long employeeId,
            BigDecimal amount,
            String isolation,
            long delayMs
    );
     Map<String, Object> enrollCourse(
            Long courseId,
            Long studentId,
            String isolation,
            long delayMs
    );
}
