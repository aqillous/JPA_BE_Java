package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.Course;
import ABB.Tech.Class2.test.entity.Employee;
import ABB.Tech.Class2.test.entity.Student;
import ABB.Tech.Class2.test.enums.ErrorCode;
import ABB.Tech.Class2.test.exception.AlreadyExistsException;
import ABB.Tech.Class2.test.exception.BusinessException;
import ABB.Tech.Class2.test.exception.InvalidRequestException;
import ABB.Tech.Class2.test.exception.NotFoundException;
import ABB.Tech.Class2.test.repository.CourseRepository;
import ABB.Tech.Class2.test.repository.EmployeeRepository;
import ABB.Tech.Class2.test.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IsolationDemoServiceImplTest {

    @Mock PlatformTransactionManager transactionManager;
    @Mock CourseRepository courseRepository;
    @Mock StudentRepository studentRepository;
    @Mock EmployeeRepository employeeRepository;
    @InjectMocks IsolationDemoServiceImpl service;

    @BeforeEach
    void txManager() {
        lenient().when(transactionManager.getTransaction(any(TransactionDefinition.class)))
                .thenReturn(mock(TransactionStatus.class));
    }

    private Course course(int capacity) {
        Course c = new Course();
        c.setId(1L);
        c.setCapacity(capacity);
        return c;
    }

    // ---------- salaryReport ----------

    @Test
    void salaryReport_returnsBothAveragesAndIsolation() {
        when(employeeRepository.findAverageSalaryByDepartmentId(1L)).thenReturn(1000.0, 1500.0);

        Map<String, Object> result = service.salaryReport(1L, "READ_COMMITTED", 0);

        assertThat(result).containsEntry("firstAvg", 1000.0)
                .containsEntry("secondAvg", 1500.0)
                .containsEntry("isolation", "READ_COMMITTED");
        verify(transactionManager).commit(any(TransactionStatus.class));
    }

    @Test
    void salaryReport_isolationNameIsCaseInsensitive() {
        when(employeeRepository.findAverageSalaryByDepartmentId(1L)).thenReturn(1.0);

        assertThat(service.salaryReport(1L, "serializable", 0)).containsEntry("isolation", "serializable");
    }

    @Test
    void salaryReport_unsupportedIsolation_throwsBeforeOpeningTransaction() {
        assertThatThrownBy(() -> service.salaryReport(1L, "DIRTY_READ", 0))
                .isInstanceOf(InvalidRequestException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.UNSUPPORTED_ISOLATION_LEVEL);
        verifyNoInteractions(employeeRepository, transactionManager);
    }

    @Test
    void salaryReport_negativeDelay_throwsAndRollsBack() {
        when(employeeRepository.findAverageSalaryByDepartmentId(1L)).thenReturn(1.0);

        assertThatThrownBy(() -> service.salaryReport(1L, "REPEATABLE_READ", -1))
                .isInstanceOf(InvalidRequestException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.INVALID_DELAY);
        verify(transactionManager).rollback(any(TransactionStatus.class));
    }

    @Test
    void salaryReport_interruptedDuringDelay_throwsBusinessAndKeepsInterruptFlag() {
        when(employeeRepository.findAverageSalaryByDepartmentId(1L)).thenReturn(1.0);
        Thread.currentThread().interrupt();
        try {
            assertThatThrownBy(() -> service.salaryReport(1L, "READ_COMMITTED", 10))
                    .isInstanceOf(BusinessException.class)
                    .extracting("errorCode").isEqualTo(ErrorCode.OPERATION_INTERRUPTED);
            assertThat(Thread.currentThread().isInterrupted()).isTrue();
        } finally {
            Thread.interrupted(); // clear the flag so other tests are not affected
        }
    }

    // ---------- raiseSalary ----------

    @Test
    void raiseSalary_addsAmountAndFlushes() {
        Employee e = new Employee();
        e.setSalary(new BigDecimal("1000.00"));
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(e));

        Map<String, Object> result = service.raiseSalary(1L, new BigDecimal("200.00"), "READ_COMMITTED", 0);

        assertThat(e.getSalary()).isEqualByComparingTo("1200.00");
        assertThat(result).containsEntry("employeeId", 1L);
        assertThat((BigDecimal) result.get("oldSalary")).isEqualByComparingTo("1000.00");
        assertThat((BigDecimal) result.get("newSalary")).isEqualByComparingTo("1200.00");
        verify(employeeRepository).saveAndFlush(e);
    }

    @Test
    void raiseSalary_missingEmployee_throwsNotFound() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.raiseSalary(1L, BigDecimal.TEN, "READ_COMMITTED", 0))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.EMPLOYEE_NOT_FOUND);
    }

    // ---------- enrollCourse ----------

    @Test
    void enrollCourse_valid_enrollsAndReportsCounts() {
        Student s = new Student();
        Course c = course(2);
        when(courseRepository.findById(1L)).thenReturn(Optional.of(c));
        when(studentRepository.findById(5L)).thenReturn(Optional.of(s));
        when(studentRepository.existsByIdAndCoursesId(5L, 1L)).thenReturn(false);
        when(studentRepository.countByCoursesId(1L)).thenReturn(1L);

        Map<String, Object> result = service.enrollCourse(1L, 5L, "SERIALIZABLE", 0);

        assertThat(s.getCourses()).containsExactly(c);
        assertThat(result).containsEntry("result", "ENROLLED")
                .containsEntry("enrolledBefore", 1L)
                .containsEntry("capacity", 2)
                .containsEntry("isolation", "SERIALIZABLE");
        verify(studentRepository).saveAndFlush(s);
    }

    @Test
    void enrollCourse_missingCourse_throwsNotFound() {
        when(courseRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.enrollCourse(1L, 5L, "READ_COMMITTED", 0))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.COURSE_NOT_FOUND);
    }

    @Test
    void enrollCourse_missingStudent_throwsNotFound() {
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course(2)));
        when(studentRepository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.enrollCourse(1L, 5L, "READ_COMMITTED", 0))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.STUDENT_NOT_FOUND);
    }

    @Test
    void enrollCourse_alreadyEnrolled_throws() {
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course(2)));
        when(studentRepository.findById(5L)).thenReturn(Optional.of(new Student()));
        when(studentRepository.existsByIdAndCoursesId(5L, 1L)).thenReturn(true);

        assertThatThrownBy(() -> service.enrollCourse(1L, 5L, "READ_COMMITTED", 0))
                .isInstanceOf(AlreadyExistsException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.STUDENT_ALREADY_ENROLLED);
        verify(studentRepository, never()).saveAndFlush(any());
    }

    @Test
    void enrollCourse_courseFull_throws() {
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course(2)));
        when(studentRepository.findById(5L)).thenReturn(Optional.of(new Student()));
        when(studentRepository.existsByIdAndCoursesId(5L, 1L)).thenReturn(false);
        when(studentRepository.countByCoursesId(1L)).thenReturn(2L);

        assertThatThrownBy(() -> service.enrollCourse(1L, 5L, "READ_COMMITTED", 0))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.COURSE_FULL);
        verify(studentRepository, never()).saveAndFlush(any());
    }
}