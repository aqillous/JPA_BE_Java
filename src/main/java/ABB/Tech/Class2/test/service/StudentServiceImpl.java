package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.Course;
import ABB.Tech.Class2.test.entity.Student;
import ABB.Tech.Class2.test.enums.ErrorCode;
import ABB.Tech.Class2.test.exception.AlreadyExistsException;
import ABB.Tech.Class2.test.exception.BusinessException;
import ABB.Tech.Class2.test.exception.NotFoundException;
import ABB.Tech.Class2.test.mapper.StudentMapper;
import ABB.Tech.Class2.test.repository.CourseRepository;
import ABB.Tech.Class2.test.repository.StudentRepository;
import ABB.Tech.Class2.test.request.StudentRequest;
import ABB.Tech.Class2.test.response.StudentResponse;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final StudentMapper studentMapper;
    private final EnrollmentService enrollmentService;


    @Override
    public StudentResponse create(StudentRequest request){
        Student student = studentMapper.toEntity(request);
        return studentMapper.toResponse(studentRepository.save(student));
    }

    @Override
    public StudentResponse getById(long id){
        Student student = studentRepository.findByIdWithCourses(id)
                .orElseThrow(() -> new NotFoundException(ErrorCode.STUDENT_NOT_FOUND, id));
        return studentMapper.toDetailResponse(student);
    }

    @Override
    public List<StudentResponse> getAll() {
        return studentMapper.toResponseList(studentRepository.findAll());
    }

    @Override
    public List<StudentResponse> getAllWithoutCourses(){
        return studentMapper.toResponseList(studentRepository.findAllWithoutCourses());
    }

    @Override
    public StudentResponse update(StudentRequest request, long id){
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(ErrorCode.STUDENT_NOT_FOUND, id));
        studentMapper.updateStudent(request , student);
        studentRepository.save(student);
        return studentMapper.toResponse(student);
    }

    @Override
    public void delete(long id){
        if (!studentRepository.existsById(id)){
            throw new NotFoundException(ErrorCode.STUDENT_NOT_FOUND, id);
        }
        studentRepository.deleteById(id);
    }

    @Override
    public StudentResponse enroll(Long studentId , Long courseId){
        Student student = studentRepository.findByIdWithCourses(studentId)
                .orElseThrow(() -> new NotFoundException(ErrorCode.STUDENT_NOT_FOUND, studentId));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException(ErrorCode.COURSE_NOT_FOUND, courseId));

        if(studentRepository.existsByIdAndCoursesId(studentId, courseId)){
            throw new AlreadyExistsException(ErrorCode.STUDENT_ALREADY_ENROLLED, studentId, courseId);
        }

        enrollmentService.reserveSeat(courseId);

        student.addCourse(course);
        studentRepository.save(student);
        return studentMapper.toDetailResponse(student);
    }

    @Override
    public void unenroll(Long studentId, Long courseId){
        Student student = studentRepository.findByIdWithCourses(studentId)
                .orElseThrow(() -> new NotFoundException(ErrorCode.STUDENT_NOT_FOUND, studentId));

        if(!courseRepository.existsById(courseId)){
            throw new NotFoundException(ErrorCode.COURSE_NOT_FOUND, courseId);
        }

        Course enrolled = student.getCourses().stream()
                .filter(c -> c.getId().equals(courseId))
                .findFirst()
                .orElseThrow(() -> new BusinessException(ErrorCode.STUDENT_NOT_ENROLLED, studentId, courseId));

        student.removeCourse(enrolled);
        studentRepository.save(student);
    }
}
