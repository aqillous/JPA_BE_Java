package ABB.Tech.Class2.test.controller;

import ABB.Tech.Class2.test.request.EmployeeRequest;
import ABB.Tech.Class2.test.request.TransferRequest;
import ABB.Tech.Class2.test.response.EmployeeResponse;
import ABB.Tech.Class2.test.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Tag(name = "Employee", description = "Manage employees, salaries and department transfers")
@RestController
@RequiredArgsConstructor
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    @Operation(summary = "Create an employee",
            description = "Returns 400 (ERR-1000) if the body is invalid, 404 (ERR-2200) if the department is missing, "
                    + "409 (ERR-2301) if the employee already exists in that department.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResponse createEmployee(@RequestBody @Valid EmployeeRequest request){
        return employeeService.create(request);
    }

    @Operation(summary = "Get an employee by id",
            description = "Returns 404 (ERR-2300) if the employee does not exist.")
    @GetMapping("/{id}")
    public EmployeeResponse getEmployeeById(@PathVariable Long id) {
        return employeeService.getById(id);
    }

    @Operation(summary = "List a department's employees",
            description = "Returns 404 (ERR-2200) if the department does not exist.")
    @GetMapping("/department/{departmentId}")
    public List<EmployeeResponse> getEmployeesByDepartmentId(@PathVariable Long departmentId) {
        return employeeService.getByDepartmentId(departmentId);
    }

    @Operation(summary = "List employees by salary range",
            description = "Returns 400 (ERR-2302) if min is greater than max, 400 (ERR-1004) if a parameter is missing.")
    @GetMapping("/salary-range")
    public List<EmployeeResponse> getEmployeesBySalaryRange(@RequestParam BigDecimal min, @RequestParam BigDecimal max){
        return employeeService.getBySalaryRange(min, max);
    }

    @Operation(summary = "Average salary of a department",
            description = "Returns 404 (ERR-2200) if the department does not exist.")
    @GetMapping("/department/{id}/average-salary")
    public Double getAverageSalary(@PathVariable Long id){
        return employeeService.getAverageSalaryByDepartmentId(id);
    }

    @Operation(summary = "Update an employee",
            description = "Returns 404 (ERR-2300) if the employee is missing, 404 (ERR-2200) if the department is missing, "
                    + "409 (ERR-2301) if a duplicate would be created.")
    @PutMapping("/{id}")
    public EmployeeResponse updateEmployee(@PathVariable Long id, @RequestBody @Valid EmployeeRequest request) {
        return employeeService.update(request , id);
    }

    @Operation(summary = "Delete an employee",
            description = "Returns 404 (ERR-2300) if the employee does not exist.")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEmployee(@PathVariable Long id) {
        employeeService.delete(id);
    }

    @Operation(summary = "Transfer an employee to another department",
            description = "Moves the employee and raises the salary by a percent. Returns 404 (ERR-2300) or 404 (ERR-2200) "
                    + "if the employee or department is missing, 400 (ERR-2303) for a bad percent, "
                    + "400 (ERR-2304) if the new salary exceeds the maximum.")
    @PostMapping("{id}/transfer")
    public EmployeeResponse transferEmployee(@PathVariable Long id, @RequestBody @Valid TransferRequest request){
        return employeeService.transfer(id , request);
    }
}