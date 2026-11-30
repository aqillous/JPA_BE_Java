package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.Course;
import ABB.Tech.Class2.test.entity.Student;
import ABB.Tech.Class2.test.mapper.CourseMapper;
import ABB.Tech.Class2.test.mapper.StudentMapper;
import ABB.Tech.Class2.test.repository.CourseRepository;
import ABB.Tech.Class2.test.repository.StudentRepository;
import ABB.Tech.Class2.test.request.CourseRequest;
import ABB.Tech.Class2.test.response.CourseResponse;
import ABB.Tech.Class2.test.response.StudentResponse;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;
    private final CourseMapper courseMapper;
    private final StudentMapper studentMapper;

    @Override
    public CourseResponse create(CourseRequest request) {
        return courseMapper.toResponse(courseRepository.save(courseMapper.toEntity(request)));
    }

    @Override
    public CourseResponse getById(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Course not found with id: " + id));
        return courseMapper.toResponse(course);
    }

    @Override
    public List<CourseResponse> getAll(){
        return courseMapper.toResponseList(courseRepository.findAll());
    }

    @Override
    public List<CourseResponse> getAllByStudentId(Long studentId){
        if(!studentRepository.existsById(studentId)){
            throw new EntityNotFoundException("Student not found with id: " + studentId);
        }
        return courseMapper.toResponseList(courseRepository.findAllByStudentsId(studentId));
    }

    @Override
    public List<StudentResponse> getAllByCourseId(Long courseId){
        if(!courseRepository.existsById(courseId)){
            throw new EntityNotFoundException("Course not found with id: " + courseId);
        }

        return studentMapper.toResponseList(studentRepository.findAllByCoursesId(courseId));
    }

    @Override
    public Long countAllByCourseId(Long courseId){
        if (!courseRepository.existsById(courseId)){
            throw new EntityNotFoundException("Course not found with id: " + courseId);
        }
        return studentRepository.countByCoursesId(courseId);
    }

    @Override
    public CourseResponse update(CourseRequest courseRequest, Long id){
        Course course = courseRepository.findById(id).
                orElseThrow(() -> new EntityNotFoundException("Course not found with id: " + id));

        if(courseRepository.existsByTitleAndIdNot(courseRequest.title(), id)){
            throw new IllegalArgumentException("Course with title " + courseRequest.title() + " already exists");
        }

        courseMapper.updateCourse(courseRequest, course);
        courseRepository.save(course);
        return courseMapper.toResponse(course);
    }

    @Override
    public void delete(Long id){
        if(!courseRepository.existsById(id)){
            throw new EntityNotFoundException("Course not found with id: " + id);
        }

        // Course is the inverse side (mappedBy): it does not own the student_course rows.
        // Deleting it directly would violate fk_sc_course, so first remove the course
        // from every student's set (the owner side), which deletes the join rows.
        List<Student> students = studentRepository.findAllByCourseIdWithCourses(id);
        for (Student student : students) {
            student.getCourses().removeIf(c -> c.getId().equals(id));
        }
        studentRepository.saveAll(students);

        courseRepository.deleteById(id);
    }
    @Override
    @Transactional
    public int bulkUpdateTeacher(Long id, String teacher) {

        if (!courseRepository.existsById(id)) {
            throw new EntityNotFoundException("Course not found: " + id);
        }

        return courseRepository.bulkUpdateTeacher(id, teacher);
    }
}
