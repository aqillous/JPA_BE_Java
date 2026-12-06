package ABB.Tech.Class2.test.controller;

import ABB.Tech.Class2.test.request.DepartmentRequest;
import ABB.Tech.Class2.test.response.DepartmentResponse;
import ABB.Tech.Class2.test.service.DepartmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DepartmentResponse createDepartment(@RequestBody @Valid DepartmentRequest request) {
        return departmentService.create(request);
    }

    @GetMapping("/{id}")
    public DepartmentResponse getDepartmentById(@PathVariable Long id) {
        return departmentService.getDepartmentById(id);
    }

    @GetMapping
    public List<DepartmentResponse> getAllDepartments() {
        return departmentService.getAllDepartments();
    }

    @GetMapping("/without-employees")
    public List<DepartmentResponse> getDepartmentsWithoutEmployees() {
        return departmentService.getDepartmentsWithoutEmployees();
    }

    @PutMapping("/{id}")
    public DepartmentResponse updateDepartment(@PathVariable Long id, @RequestBody @Valid DepartmentRequest request) {
        return departmentService.update(request , id);
    }

    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void  deleteDepartment(@PathVariable Long id){
        departmentService.delete(id);
    }

    @GetMapping("/location/{location}")
    public List<DepartmentResponse> getDepartmentByLocation(@PathVariable String location) {
        return departmentService.getAllByLocation(location);
    }
}
