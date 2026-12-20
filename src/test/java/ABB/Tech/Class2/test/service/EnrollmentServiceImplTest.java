package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.Course;
import ABB.Tech.Class2.test.enums.ErrorCode;
import ABB.Tech.Class2.test.exception.BusinessException;
import ABB.Tech.Class2.test.exception.NotFoundException;
import ABB.Tech.Class2.test.repository.CourseRepository;
import ABB.Tech.Class2.test.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceImplTest {

    @Mock CourseRepository courseRepository;
    @Mock StudentRepository studentRepository;
    @InjectMocks EnrollmentServiceImpl service;

    private Course course(int capacity) {
        Course c = new Course();
        c.setId(1L);
        c.setCapacity(capacity);
        return c;
    }

    @Test
    void reserveSeat_seatsLeft_passes() {
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course(2)));
        when(studentRepository.countByCoursesId(1L)).thenReturn(1L);

        assertThatCode(() -> service.reserveSeat(1L)).doesNotThrowAnyException();
    }

    @Test
    void reserveSeat_courseFull_throwsCourseFull() {
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course(2)));
        when(studentRepository.countByCoursesId(1L)).thenReturn(2L);

        assertThatThrownBy(() -> service.reserveSeat(1L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.COURSE_FULL);
    }

    @Test
    void reserveSeat_unknownCourse_throwsNotFound() {
        when(courseRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.reserveSeat(1L))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.COURSE_NOT_FOUND);
    }
}