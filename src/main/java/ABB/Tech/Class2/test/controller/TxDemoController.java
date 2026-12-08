package ABB.Tech.Class2.test.controller;

import ABB.Tech.Class2.test.service.EnrollmentService;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Hidden
@RestController
@RequestMapping("/tx-demo")
@RequiredArgsConstructor
public class TxDemoController {

    private final EnrollmentService enrollmentService;

    @PostMapping("/reserve-seat/{courseId}")
    @ResponseStatus(HttpStatus.CREATED)
    public String reserveSeat(@PathVariable Long courseId) {
        enrollmentService.reserveSeat(courseId);

        return "Seat successfully reserved";
    }
}
