package ABB.Tech.Class2.test.controller;

import ABB.Tech.Class2.test.entity.Student;
import ABB.Tech.Class2.test.request.StudentRequest;
import ABB.Tech.Class2.test.response.StudentResponse;
import ABB.Tech.Class2.test.response.UserResponse;
import ABB.Tech.Class2.test.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentResponse createStudent(@RequestBody @Valid StudentRequest studentRequest){
        return studentService.create(studentRequest);
    }

    @GetMapping("/{id}")
    public StudentResponse getStudentById (@PathVariable Long id) {
        return studentService.getById(id);
    }

    @GetMapping
    public List<StudentResponse> getAllStudents(){
        return studentService.getAll();
    }

    @GetMapping("/without-courses")
    public List<StudentResponse> getAllStudentsWithoutCourses(){
        return studentService.getAllWithoutCourses();
    }

    @PutMapping("/{id}")
    public StudentResponse updateStudent(@PathVariable Long id, @RequestBody @Valid StudentRequest studentRequest) {
        return studentService.update(studentRequest , id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStudent(@PathVariable Long id){
        studentService.delete(id);
    }

    @PostMapping("/{studentId}/courses/{courseId}")
    @ResponseStatus(HttpStatus.CREATED)
    public StudentResponse enrollStudent(@PathVariable Long studentId, @PathVariable Long courseId){
        return studentService.enroll(studentId, courseId);
    }

    @DeleteMapping("/{studentId}/courses/{courseId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unenrollStudent(@PathVariable Long studentId, @PathVariable Long courseId) {
        studentService.unenroll(studentId, courseId);
    }
}
