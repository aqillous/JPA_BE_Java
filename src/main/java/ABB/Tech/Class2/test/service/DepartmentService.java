package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.request.DepartmentRequest;
import ABB.Tech.Class2.test.response.DepartmentResponse;

import java.util.List;

public interface DepartmentService {
    DepartmentResponse create(DepartmentRequest request);
    DepartmentResponse getDepartmentById(Long id);
    List<DepartmentResponse> getAllDepartments();
    List<DepartmentResponse> getDepartmentsWithoutEmployees();
    DepartmentResponse update(DepartmentRequest request, Long id);
    void delete(Long id);
    List<DepartmentResponse> getAllByLocation(String location);
}
