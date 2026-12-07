package ABB.Tech.Class2.test.controller;

import ABB.Tech.Class2.test.request.CourseRequest;
import ABB.Tech.Class2.test.response.CourseResponse;
import ABB.Tech.Class2.test.response.StudentResponse;
import ABB.Tech.Class2.test.service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/courses")
public class CourseController {

    private final CourseService courseService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CourseResponse createCourse(@RequestBody @Valid CourseRequest request) {
        return courseService.create(request);
    }

    @GetMapping
    public List<CourseResponse> getAllCourses() {
        return courseService.getAll();
    }

    @GetMapping("/{id}")
    public CourseResponse getCourseById(@PathVariable Long id) {
        return courseService.getById(id);
    }

    @GetMapping("/student/{studentId}")
    public List<CourseResponse> getAllCoursesByStudentId(@PathVariable Long studentId) {
        return courseService.getAllByStudentId(studentId);
    }

    @GetMapping("/{courseId}/students")
    public List<StudentResponse> getAllStudentsByCourseId(@PathVariable Long courseId){
        return courseService.getAllByCourseId(courseId);
    }

    @GetMapping("/{courseId}/students/count")
    public Long countAllStudentsByCourseId(@PathVariable Long courseId){
        return courseService.countAllByCourseId(courseId);
    }

    @PutMapping("/{id}")
    public CourseResponse updateCourse(@PathVariable Long id, @RequestBody @Valid CourseRequest request) {
        return courseService.update(request , id);
    }

    @DeleteMapping("/{id}")
    public void deleteCourse(@PathVariable Long id) {
        courseService.delete(id);
    }

    @PutMapping("/{id}/bulk-teacher")
    public int bulkUpdateTeacher(
            @PathVariable Long id,
            @RequestParam String teacher
    ) {
        return courseService.bulkUpdateTeacher(id, teacher);
    }
}
