package ABB.Tech.Class2.test.controller;

import ABB.Tech.Class2.test.request.StudentRequest;
import ABB.Tech.Class2.test.response.StudentResponse;
import ABB.Tech.Class2.test.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Student", description = "Create, read, update and delete students and manage their course enrollment")
@RestController
@RequiredArgsConstructor
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;

    @Operation(summary = "Create a student",
            description = "Creates a new student. Returns 400 (ERR-1000) if the body is invalid.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentResponse createStudent(@RequestBody @Valid StudentRequest studentRequest){
        return studentService.create(studentRequest);
    }

    @Operation(summary = "Get a student by id",
            description = "Returns the student with its courses. Returns 404 (ERR-2000) if the student does not exist.")
    @GetMapping("/{id}")
    public StudentResponse getStudentById (@PathVariable Long id) {
        return studentService.getById(id);
    }

    @Operation(summary = "List all students", description = "Returns every student.")
    @GetMapping
    public List<StudentResponse> getAllStudents(){
        return studentService.getAll();
    }

    @Operation(summary = "List students without courses",
            description = "Returns students that are not enrolled in any course.")
    @GetMapping("/without-courses")
    public List<StudentResponse> getAllStudentsWithoutCourses(){
        return studentService.getAllWithoutCourses();
    }

    @Operation(summary = "Update a student",
            description = "Replaces the student's data. Returns 404 (ERR-2000) if the student does not exist, 400 (ERR-1000) if the body is invalid.")
    @PutMapping("/{id}")
    public StudentResponse updateStudent(@PathVariable Long id, @RequestBody @Valid StudentRequest studentRequest) {
        return studentService.update(studentRequest , id);
    }

    @Operation(summary = "Delete a student",
            description = "Deletes the student. Returns 404 (ERR-2000) if the student does not exist.")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStudent(@PathVariable Long id){
        studentService.delete(id);
    }

    @Operation(summary = "Enroll a student in a course",
            description = "Returns 404 (ERR-2000) if the student is missing, 404 (ERR-2100) if the course is missing, "
                    + "409 (ERR-2001) if already enrolled, 409 (ERR-2103) if the course is full.")
    @PostMapping("/{studentId}/courses/{courseId}")
    @ResponseStatus(HttpStatus.CREATED)
    public StudentResponse enrollStudent(@PathVariable Long studentId, @PathVariable Long courseId){
        return studentService.enroll(studentId, courseId);
    }

    @Operation(summary = "Remove a student from a course",
            description = "Returns 404 (ERR-2000) if the student is missing, 404 (ERR-2100) if the course is missing, "
                    + "409 (ERR-2002) if the student is not enrolled.")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{studentId}/courses/{courseId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unenrollStudent(@PathVariable Long studentId, @PathVariable Long courseId) {
        studentService.unenroll(studentId, courseId);
    }
}