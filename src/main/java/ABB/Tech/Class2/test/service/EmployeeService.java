package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.request.EmployeeRequest;
import ABB.Tech.Class2.test.request.TransferRequest;
import ABB.Tech.Class2.test.response.EmployeeResponse;

import java.math.BigDecimal;
import java.util.List;

public interface EmployeeService {

    EmployeeResponse create(EmployeeRequest request);
    EmployeeResponse getById(Long id);
    List<EmployeeResponse> getByDepartmentId(Long departmentId);
    List<EmployeeResponse> getBySalaryRange(BigDecimal min , BigDecimal max);
    Double getAverageSalaryByDepartmentId(Long departmentId);
    EmployeeResponse update(EmployeeRequest request, Long id);
    void delete(Long id);
    EmployeeResponse transfer(Long id, TransferRequest transferRequest);
}
