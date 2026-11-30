package ABB.Tech.Class2.test.mapper;

import ABB.Tech.Class2.test.entity.Student;
import ABB.Tech.Class2.test.request.StudentRequest;
import ABB.Tech.Class2.test.response.StudentResponse;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface StudentMapper {

    @Mapping(target = "id" , ignore = true)
    @Mapping(target = "courses" , ignore = true)
    Student toEntity(StudentRequest request);

    @Mapping(target = "courses" , ignore = true)
    StudentResponse toResponse(Student student);

    @Named("withCourses")
    StudentResponse toDetailResponse(Student student);

    List<StudentResponse> toResponseList(List<Student> students);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "courses" , ignore = true)
    void updateStudent(StudentRequest request, @MappingTarget Student student);
}
