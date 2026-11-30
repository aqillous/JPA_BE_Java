package ABB.Tech.Class2.test.mapper;

import ABB.Tech.Class2.test.entity.Course;
import ABB.Tech.Class2.test.request.CourseRequest;
import ABB.Tech.Class2.test.response.CourseResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CourseMapper {

    @Mapping(target = "id" , ignore = true)
    @Mapping(target = "students" , ignore = true)
    Course toEntity(CourseRequest request);
    CourseResponse toResponse(Course course);
    List<CourseResponse> toResponseList(List<Course> courses);

    @Mapping(target = "id" , ignore = true)
    @Mapping(target = "students" , ignore = true)
    void updateCourse(CourseRequest request,@MappingTarget Course course);
}
