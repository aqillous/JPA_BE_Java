package ABB.Tech.Class2.test.controller;

import ABB.Tech.Class2.test.request.DepartmentRequest;
import ABB.Tech.Class2.test.response.DepartmentResponse;
import ABB.Tech.Class2.test.service.DepartmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Department", description = "Manage departments")
@RestController
@RequiredArgsConstructor
@RequestMapping("/departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    @Operation(summary = "Create a department",
            description = "Returns 400 (ERR-1000) if the body is invalid (e.g. empty name), 409 (ERR-2201) if the name already exists.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DepartmentResponse createDepartment(@RequestBody @Valid DepartmentRequest request) {
        return departmentService.create(request);
    }

    @Operation(summary = "Get a department by id",
            description = "Returns the department with its employees. Returns 404 (ERR-2200) if it does not exist.")
    @GetMapping("/{id}")
    public DepartmentResponse getDepartmentById(@PathVariable Long id) {
        return departmentService.getDepartmentById(id);
    }

    @Operation(summary = "List all departments", description = "Returns every department.")
    @GetMapping
    public List<DepartmentResponse> getAllDepartments() {
        return departmentService.getAllDepartments();
    }

    @Operation(summary = "List departments without employees",
            description = "Returns departments that have no employees.")
    @GetMapping("/without-employees")
    public List<DepartmentResponse> getDepartmentsWithoutEmployees() {
        return departmentService.getDepartmentsWithoutEmployees();
    }

    @Operation(summary = "Update a department",
            description = "Returns 404 (ERR-2200) if it does not exist, 409 (ERR-2202) if the name is used by another department.")
    @PutMapping("/{id}")
    public DepartmentResponse updateDepartment(@PathVariable Long id, @RequestBody @Valid DepartmentRequest request) {
        return departmentService.update(request , id);
    }

    @Operation(summary = "Delete a department",
            description = "Returns 404 (ERR-2200) if it does not exist, 409 (ERR-2203) if it still has employees.")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void  deleteDepartment(@PathVariable Long id){
        departmentService.delete(id);
    }

    @Operation(summary = "List departments by location",
            description = "Returns departments whose location matches exactly.")
    @GetMapping("/location/{location}")
    public List<DepartmentResponse> getDepartmentByLocation(@PathVariable String location) {
        return departmentService.getAllByLocation(location);
    }
}