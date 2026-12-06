package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.request.CourseRequest;
import ABB.Tech.Class2.test.response.CourseResponse;
import ABB.Tech.Class2.test.response.StudentResponse;

import java.util.List;

public interface CourseService {
    CourseResponse create(CourseRequest request);
    CourseResponse getById(Long id);
    List<CourseResponse> getAll();
    List<CourseResponse> getAllByStudentId(Long studentId);
    List<StudentResponse> getAllByCourseId(Long courseId);
    Long countAllByCourseId(Long courseId);
    CourseResponse update(CourseRequest courseRequest, Long id);
    void delete(Long id);
    int bulkUpdateTeacher(Long id, String teacher);
}
