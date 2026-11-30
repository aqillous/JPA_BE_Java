package ABB.Tech.Class2.test.mapper;

import ABB.Tech.Class2.test.entity.Employee;
import ABB.Tech.Class2.test.request.EmployeeRequest;
import ABB.Tech.Class2.test.response.EmployeeResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface EmployeeMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target  = "department", ignore = true )
    Employee toEntity(EmployeeRequest request);

    @Mapping(source = "department.id", target = "departmentId")
    @Mapping(source = "department.name", target = "departmentName")
    EmployeeResponse toResponse(Employee employee);

    List<EmployeeResponse> toResponseList(List<Employee> employees);

    @Mapping(target = "id", ignore = true)
    @Mapping(target  = "department", ignore = true )
    void updateEntity(EmployeeRequest request, @MappingTarget Employee employee);
}
