
package ABB.Tech.Class2.test.controller;

import ABB.Tech.Class2.test.service.IsolationDemoService;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@Hidden
@RestController
@RequestMapping("/isolation")
@RequiredArgsConstructor
public class IsolationDemoController {

    private final IsolationDemoService isolationDemoService;

    // D1
    @GetMapping("/departments/{id}/salary-report")
    public Map<String, Object> salaryReport(
            @PathVariable Long id,
            @RequestParam(defaultValue = "READ_COMMITTED")
            String isolation,
            @RequestParam(defaultValue = "8000")
            long delayMs
    ) {

        return isolationDemoService.salaryReport(
                id, isolation, delayMs
        );
    }

    // D2
    @PostMapping("/employees/{id}/raise")
    public Map<String, Object> raiseSalary(
            @PathVariable Long id,
            @RequestParam BigDecimal amount,
            @RequestParam(defaultValue = "READ_COMMITTED")
            String isolation,
            @RequestParam(defaultValue = "8000")
            long delayMs
    ) {

        return isolationDemoService.raiseSalary(
                id, amount, isolation, delayMs
        );
    }

    // D3
    @PostMapping("/courses/{courseId}/enroll/{studentId}")
    public Map<String, Object> enroll(
            @PathVariable Long courseId,
            @PathVariable Long studentId,
            @RequestParam(defaultValue = "REPEATABLE_READ")
            String isolation,
            @RequestParam(defaultValue = "8000")
            long delayMs
    ) {

        return isolationDemoService.enrollCourse(
                courseId, studentId, isolation, delayMs
        );
    }
}
