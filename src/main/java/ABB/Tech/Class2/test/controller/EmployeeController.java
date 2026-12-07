package ABB.Tech.Class2.test.controller;

import ABB.Tech.Class2.test.entity.Employee;
import ABB.Tech.Class2.test.request.EmployeeRequest;
import ABB.Tech.Class2.test.request.TransferRequest;
import ABB.Tech.Class2.test.response.EmployeeResponse;
import ABB.Tech.Class2.test.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResponse createEmployee(@RequestBody @Valid EmployeeRequest request){
        return employeeService.create(request);
    }

    @GetMapping("/{id}")
    public EmployeeResponse getEmployeeById(@PathVariable Long id) {
        return employeeService.getById(id);
    }

    @GetMapping("/department/{departmentId}")
    public List<EmployeeResponse> getEmployeesByDepartmentId(@PathVariable Long departmentId) {
        return employeeService.getByDepartmentId(departmentId);
    }

    @GetMapping("/salary-range")
    public List<EmployeeResponse> getEmployeesBySalaryRange(@RequestParam BigDecimal min, @RequestParam BigDecimal max){
        return employeeService.getBySalaryRange(min, max);
    }

    @GetMapping("/department/{id}/average-salary")
    public Double getAverageSalary(@PathVariable Long id){
        return employeeService.getAverageSalaryByDepartmentId(id);
    }

    @PutMapping("/{id}")
    public EmployeeResponse updateEmployee(@PathVariable Long id, @RequestBody @Valid EmployeeRequest request) {
        return employeeService.update(request , id);
    }

    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEmployee(@PathVariable Long id) {
        employeeService.delete(id);
    }

    @PostMapping("{id}/transfer")
    public EmployeeResponse transferEmployee(@PathVariable Long id, @RequestBody @Valid TransferRequest request){
        return employeeService.transfer(id , request);
    }


}
