package ABB.Tech.Class2.test.response;


import java.util.List;

public record DepartmentResponse(
        Long id,
        String name,
        String location,
        String phone,
        List<EmployeeResponse> employees
) {
}
