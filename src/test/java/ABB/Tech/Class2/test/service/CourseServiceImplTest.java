package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.Course;
import ABB.Tech.Class2.test.entity.Student;
import ABB.Tech.Class2.test.enums.ErrorCode;
import ABB.Tech.Class2.test.exception.AlreadyExistsException;
import ABB.Tech.Class2.test.exception.NotFoundException;
import ABB.Tech.Class2.test.mapper.CourseMapper;
import ABB.Tech.Class2.test.mapper.StudentMapper;
import ABB.Tech.Class2.test.repository.CourseRepository;
import ABB.Tech.Class2.test.repository.StudentRepository;
import ABB.Tech.Class2.test.request.CourseRequest;
import ABB.Tech.Class2.test.response.CourseResponse;
import ABB.Tech.Class2.test.response.StudentResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceImplTest {

    @Mock CourseRepository courseRepository;
    @Mock StudentRepository studentRepository;
    @Mock CourseMapper courseMapper;
    @Mock StudentMapper studentMapper;
    @InjectMocks CourseServiceImpl service;

    private final CourseRequest request = new CourseRequest("Java", 5, "Mr. Aliyev", 20);

    private Course course(Long id) {
        Course c = new Course();
        c.setId(id);
        return c;
    }

    @Test
    void create_newTitle_saves() {
        Course entity = new Course();
        CourseResponse response = mock(CourseResponse.class);
        when(courseRepository.existsByTitle("Java")).thenReturn(false);
        when(courseMapper.toEntity(request)).thenReturn(entity);
        when(courseRepository.save(entity)).thenReturn(entity);
        when(courseMapper.toResponse(entity)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
    }

    @Test
    void create_duplicateTitle_throws() {
        when(courseRepository.existsByTitle("Java")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(AlreadyExistsException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.COURSE_ALREADY_EXISTS);
        verify(courseRepository, never()).save(any());
    }

    @Test
    void getById_found() {
        Course c = course(1L);
        CourseResponse response = mock(CourseResponse.class);
        when(courseRepository.findById(1L)).thenReturn(Optional.of(c));
        when(courseMapper.toResponse(c)).thenReturn(response);

        assertThat(service.getById(1L)).isSameAs(response);
    }

    @Test
    void getById_missing_throwsNotFound() {
        when(courseRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(1L))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.COURSE_NOT_FOUND);
    }

    @Test
    void getAll_mapsEveryCourse() {
        List<Course> courses = List.of(course(1L));
        List<CourseResponse> responses = List.of(mock(CourseResponse.class));
        when(courseRepository.findAll()).thenReturn(courses);
        when(courseMapper.toResponseList(courses)).thenReturn(responses);

        assertThat(service.getAll()).isSameAs(responses);
    }

    @Test
    void getAllByStudentId_existingStudent() {
        List<Course> courses = List.of(course(1L));
        List<CourseResponse> responses = List.of(mock(CourseResponse.class));
        when(studentRepository.existsById(5L)).thenReturn(true);
        when(courseRepository.findAllByStudentsId(5L)).thenReturn(courses);
        when(courseMapper.toResponseList(courses)).thenReturn(responses);

        assertThat(service.getAllByStudentId(5L)).isSameAs(responses);
    }

    @Test
    void getAllByStudentId_missingStudent_throwsStudentNotFound() {
        when(studentRepository.existsById(5L)).thenReturn(false);

        assertThatThrownBy(() -> service.getAllByStudentId(5L))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.STUDENT_NOT_FOUND);
    }

    @Test
    void getAllByCourseId_existingCourse() {
        List<Student> students = List.of(new Student());
        List<StudentResponse> responses = List.of(mock(StudentResponse.class));
        when(courseRepository.existsById(1L)).thenReturn(true);
        when(studentRepository.findAllByCoursesId(1L)).thenReturn(students);
        when(studentMapper.toResponseList(students)).thenReturn(responses);

        assertThat(service.getAllByCourseId(1L)).isSameAs(responses);
    }

    @Test
    void getAllByCourseId_missingCourse_throwsNotFound() {
        when(courseRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> service.getAllByCourseId(1L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void countAllByCourseId_existingCourse_returnsCount() {
        when(courseRepository.existsById(1L)).thenReturn(true);
        when(studentRepository.countByCoursesId(1L)).thenReturn(7L);

        assertThat(service.countAllByCourseId(1L)).isEqualTo(7L);
    }

    @Test
    void countAllByCourseId_missingCourse_throwsNotFound() {
        when(courseRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> service.countAllByCourseId(1L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void update_valid_updatesAndSaves() {
        Course c = course(1L);
        CourseResponse response = mock(CourseResponse.class);
        when(courseRepository.findById(1L)).thenReturn(Optional.of(c));
        when(courseRepository.existsByTitleAndIdNot("Java", 1L)).thenReturn(false);
        when(courseMapper.toResponse(c)).thenReturn(response);

        assertThat(service.update(request, 1L)).isSameAs(response);
        verify(courseMapper).updateCourse(request, c);
        verify(courseRepository).save(c);
    }

    @Test
    void update_missing_throwsNotFound() {
        when(courseRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(request, 1L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void update_titleTaken_throwsAlreadyExists() {
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course(1L)));
        when(courseRepository.existsByTitleAndIdNot("Java", 1L)).thenReturn(true);

        assertThatThrownBy(() -> service.update(request, 1L)).isInstanceOf(AlreadyExistsException.class);
        verify(courseRepository, never()).save(any());
    }

    @Test
    void delete_detachesCourseFromStudentsBeforeDeleting() {
        Course target = course(1L);
        Course other = course(2L);
        Student s = new Student();
        s.setCourses(new HashSet<>(List.of(target, other)));
        List<Student> students = List.of(s);
        when(courseRepository.existsById(1L)).thenReturn(true);
        when(studentRepository.findAllByCourseIdWithCourses(1L)).thenReturn(students);

        service.delete(1L);

        assertThat(s.getCourses()).containsExactly(other);
        var order = inOrder(studentRepository, courseRepository);
        order.verify(studentRepository).saveAll(students);
        order.verify(courseRepository).deleteById(1L);
    }

    @Test
    void delete_missing_throwsNotFound() {
        when(courseRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(1L)).isInstanceOf(NotFoundException.class);
        verify(courseRepository, never()).deleteById(any());
    }

    @Test
    void bulkUpdateTeacher_existing_returnsUpdatedRows() {
        when(courseRepository.existsById(1L)).thenReturn(true);
        when(courseRepository.bulkUpdateTeacher(1L, "New Teacher")).thenReturn(1);

        assertThat(service.bulkUpdateTeacher(1L, "New Teacher")).isEqualTo(1);
    }

    @Test
    void bulkUpdateTeacher_missing_throwsNotFound() {
        when(courseRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> service.bulkUpdateTeacher(1L, "x")).isInstanceOf(NotFoundException.class);
        verify(courseRepository, never()).bulkUpdateTeacher(any(), any());
    }
}