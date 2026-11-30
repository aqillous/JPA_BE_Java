package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.request.StudentRequest;
import ABB.Tech.Class2.test.response.StudentResponse;
import org.springframework.stereotype.Service;

import java.util.List;


public interface StudentService {
    StudentResponse create(StudentRequest request);
    StudentResponse getById(long id);
    List<StudentResponse> getAll();
    List<StudentResponse> getAllWithoutCourses();
    StudentResponse update(StudentRequest request, long id);
    void delete(long id);
    StudentResponse enroll(Long studentId , Long courseId);
    void unenroll(Long studentId, Long courseId);
}
