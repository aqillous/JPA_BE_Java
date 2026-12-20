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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceImplTest {

    @Mock StudentRepository studentRepository;
    @Mock CourseRepository courseRepository;
    @Mock StudentMapper studentMapper;
    @Mock EnrollmentService enrollmentService;
    @InjectMocks StudentServiceImpl service;

    private final StudentRequest request = new StudentRequest("Aqil", "Safarli", 21);

    private Course course(Long id) {
        Course c = new Course();
        c.setId(id);
        return c;
    }

    @Test
    void create_savesMappedStudent() {
        Student s = new Student();
        StudentResponse response = mock(StudentResponse.class);
        when(studentMapper.toEntity(request)).thenReturn(s);
        when(studentRepository.save(s)).thenReturn(s);
        when(studentMapper.toResponse(s)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
    }

    @Test
    void getById_found_returnsDetailResponse() {
        Student s = new Student();
        StudentResponse response = mock(StudentResponse.class);
        when(studentRepository.findByIdWithCourses(1L)).thenReturn(Optional.of(s));
        when(studentMapper.toDetailResponse(s)).thenReturn(response);

        assertThat(service.getById(1L)).isSameAs(response);
    }

    @Test
    void getById_missing_throwsNotFound() {
        when(studentRepository.findByIdWithCourses(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(1L))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.STUDENT_NOT_FOUND);
    }

    @Test
    void getAll_mapsAll() {
        List<Student> list = List.of(new Student());
        List<StudentResponse> responses = List.of(mock(StudentResponse.class));
        when(studentRepository.findAll()).thenReturn(list);
        when(studentMapper.toResponseList(list)).thenReturn(responses);

        assertThat(service.getAll()).isSameAs(responses);
    }

    @Test
    void getAllWithoutCourses_usesDedicatedQuery() {
        List<Student> list = List.of(new Student());
        List<StudentResponse> responses = List.of(mock(StudentResponse.class));
        when(studentRepository.findAllWithoutCourses()).thenReturn(list);
        when(studentMapper.toResponseList(list)).thenReturn(responses);

        assertThat(service.getAllWithoutCourses()).isSameAs(responses);
    }

    @Test
    void update_found_updatesAndSaves() {
        Student s = new Student();
        StudentResponse response = mock(StudentResponse.class);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(s));
        when(studentMapper.toResponse(s)).thenReturn(response);

        assertThat(service.update(request, 1L)).isSameAs(response);
        verify(studentMapper).updateStudent(request, s);
        verify(studentRepository).save(s);
    }

    @Test
    void update_missing_throwsNotFound() {
        when(studentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(request, 1L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void delete_existing_deletes() {
        when(studentRepository.existsById(1L)).thenReturn(true);

        service.delete(1L);

        verify(studentRepository).deleteById(1L);
    }

    @Test
    void delete_missing_throwsNotFound() {
        when(studentRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(1L)).isInstanceOf(NotFoundException.class);
        verify(studentRepository, never()).deleteById(any());
    }

    // ---------- enroll ----------

    @Test
    void enroll_valid_reservesSeatAndAddsCourse() {
        Student s = new Student();
        Course c = course(2L);
        StudentResponse response = mock(StudentResponse.class);
        when(studentRepository.findByIdWithCourses(1L)).thenReturn(Optional.of(s));
        when(courseRepository.findById(2L)).thenReturn(Optional.of(c));
        when(studentRepository.existsByIdAndCoursesId(1L, 2L)).thenReturn(false);
        when(studentMapper.toDetailResponse(s)).thenReturn(response);

        assertThat(service.enroll(1L, 2L)).isSameAs(response);

        assertThat(s.getCourses()).containsExactly(c);
        verify(enrollmentService).reserveSeat(2L);
        verify(studentRepository).save(s);
    }

    @Test
    void enroll_missingStudent_throwsStudentNotFound() {
        when(studentRepository.findByIdWithCourses(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.enroll(1L, 2L))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.STUDENT_NOT_FOUND);
    }

    @Test
    void enroll_missingCourse_throwsCourseNotFound() {
        when(studentRepository.findByIdWithCourses(1L)).thenReturn(Optional.of(new Student()));
        when(courseRepository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.enroll(1L, 2L))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.COURSE_NOT_FOUND);
    }

    @Test
    void enroll_alreadyEnrolled_throwsAndSkipsSeatReservation() {
        when(studentRepository.findByIdWithCourses(1L)).thenReturn(Optional.of(new Student()));
        when(courseRepository.findById(2L)).thenReturn(Optional.of(course(2L)));
        when(studentRepository.existsByIdAndCoursesId(1L, 2L)).thenReturn(true);

        assertThatThrownBy(() -> service.enroll(1L, 2L))
                .isInstanceOf(AlreadyExistsException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.STUDENT_ALREADY_ENROLLED);
        verifyNoInteractions(enrollmentService);
    }

    @Test
    void enroll_courseFull_propagatesAndDoesNotSave() {
        when(studentRepository.findByIdWithCourses(1L)).thenReturn(Optional.of(new Student()));
        when(courseRepository.findById(2L)).thenReturn(Optional.of(course(2L)));
        when(studentRepository.existsByIdAndCoursesId(1L, 2L)).thenReturn(false);
        doThrow(new BusinessException(ErrorCode.COURSE_FULL, 2L)).when(enrollmentService).reserveSeat(2L);

        assertThatThrownBy(() -> service.enroll(1L, 2L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.COURSE_FULL);
        verify(studentRepository, never()).save(any());
    }

    // ---------- unenroll ----------

    @Test
    void unenroll_enrolled_removesCourseAndSaves() {
        Student s = new Student();
        Course c = course(2L);
        s.addCourse(c);
        when(studentRepository.findByIdWithCourses(1L)).thenReturn(Optional.of(s));
        when(courseRepository.existsById(2L)).thenReturn(true);

        service.unenroll(1L, 2L);

        assertThat(s.getCourses()).isEmpty();
        verify(studentRepository).save(s);
    }

    @Test
    void unenroll_missingStudent_throwsNotFound() {
        when(studentRepository.findByIdWithCourses(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.unenroll(1L, 2L))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.STUDENT_NOT_FOUND);
    }

    @Test
    void unenroll_missingCourse_throwsNotFound() {
        when(studentRepository.findByIdWithCourses(1L)).thenReturn(Optional.of(new Student()));
        when(courseRepository.existsById(2L)).thenReturn(false);

        assertThatThrownBy(() -> service.unenroll(1L, 2L))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.COURSE_NOT_FOUND);
    }

    @Test
    void unenroll_notEnrolled_throwsBusiness() {
        Student s = new Student();
        s.addCourse(course(3L));
        when(studentRepository.findByIdWithCourses(1L)).thenReturn(Optional.of(s));
        when(courseRepository.existsById(2L)).thenReturn(true);

        assertThatThrownBy(() -> service.unenroll(1L, 2L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.STUDENT_NOT_ENROLLED);
        verify(studentRepository, never()).save(any());
    }
}