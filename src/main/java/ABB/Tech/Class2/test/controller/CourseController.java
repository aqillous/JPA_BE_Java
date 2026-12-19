package ABB.Tech.Class2.test.controller;

import ABB.Tech.Class2.test.request.CourseRequest;
import ABB.Tech.Class2.test.response.CourseResponse;
import ABB.Tech.Class2.test.response.StudentResponse;
import ABB.Tech.Class2.test.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Course", description = "Manage courses and look up their students")
@RestController
@RequiredArgsConstructor
@RequestMapping("/courses")
public class CourseController {

    private final CourseService courseService;

    @Operation(summary = "Create a course",
            description = "Returns 400 (ERR-1000) if the body is invalid, 409 (ERR-2101) if the title already exists.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CourseResponse createCourse(@RequestBody @Valid CourseRequest request) {
        return courseService.create(request);
    }

    @Operation(summary = "List all courses", description = "Returns every course.")
    @GetMapping
    public List<CourseResponse> getAllCourses() {
        return courseService.getAll();
    }

    @Operation(summary = "Get a course by id",
            description = "Returns 404 (ERR-2100) if the course does not exist.")
    @GetMapping("/{id}")
    public CourseResponse getCourseById(@PathVariable Long id) {
        return courseService.getById(id);
    }

    @Operation(summary = "List a student's courses",
            description = "Returns 404 (ERR-2000) if the student does not exist.")
    @GetMapping("/student/{studentId}")
    public List<CourseResponse> getAllCoursesByStudentId(@PathVariable Long studentId) {
        return courseService.getAllByStudentId(studentId);
    }

    @Operation(summary = "List a course's students",
            description = "Returns 404 (ERR-2100) if the course does not exist.")
    @GetMapping("/{courseId}/students")
    public List<StudentResponse> getAllStudentsByCourseId(@PathVariable Long courseId){
        return courseService.getAllByCourseId(courseId);
    }

    @Operation(summary = "Count a course's students",
            description = "Returns 404 (ERR-2100) if the course does not exist.")
    @GetMapping("/{courseId}/students/count")
    public Long countAllStudentsByCourseId(@PathVariable Long courseId){
        return courseService.countAllByCourseId(courseId);
    }

    @Operation(summary = "Update a course",
            description = "Returns 404 (ERR-2100) if the course does not exist, 409 (ERR-2102) if the title is used by another course.")
    @PutMapping("/{id}")
    public CourseResponse updateCourse(@PathVariable Long id, @RequestBody @Valid CourseRequest request) {
        return courseService.update(request , id);
    }

    @Operation(summary = "Delete a course",
            description = "Removes the course from all students, then deletes it. Returns 404 (ERR-2100) if it does not exist.")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public void deleteCourse(@PathVariable Long id) {
        courseService.delete(id);
    }

    @Operation(summary = "Bulk-update a course's teacher",
            description = "Returns the number of updated rows. Returns 404 (ERR-2100) if the course does not exist.")
    @PutMapping("/{id}/bulk-teacher")
    public int bulkUpdateTeacher(
            @PathVariable Long id,
            @RequestParam String teacher
    ) {
        return courseService.bulkUpdateTeacher(id, teacher);
    }
}