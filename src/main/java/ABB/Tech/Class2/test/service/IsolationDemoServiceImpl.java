package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.Course;
import ABB.Tech.Class2.test.entity.Employee;
import ABB.Tech.Class2.test.entity.Student;
import ABB.Tech.Class2.test.repository.CourseRepository;
import ABB.Tech.Class2.test.repository.EmployeeRepository;
import ABB.Tech.Class2.test.repository.StudentRepository;
import ABB.Tech.Class2.test.enums.ErrorCode;
import ABB.Tech.Class2.test.exception.AlreadyExistsException;
import ABB.Tech.Class2.test.exception.BusinessException;
import ABB.Tech.Class2.test.exception.InvalidRequestException;
import ABB.Tech.Class2.test.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class IsolationDemoServiceImpl implements IsolationDemoService {

    private final PlatformTransactionManager platformTransactionManager;
    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;
    private final EmployeeRepository employeeRepository;


    private TransactionTemplate transactionTemplate (
            String isolation
    ){
        TransactionTemplate template = new TransactionTemplate(platformTransactionManager);
        template.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);

        template.setIsolationLevel(
                switch (isolation.toUpperCase()){

                    case "READ_COMMITTED" -> TransactionDefinition.ISOLATION_READ_COMMITTED;
                    case "REPEATABLE_READ" -> TransactionDefinition.ISOLATION_REPEATABLE_READ;
                    case "SERIALIZABLE" -> TransactionDefinition.ISOLATION_SERIALIZABLE;
                    default -> throw new
                            InvalidRequestException(ErrorCode.UNSUPPORTED_ISOLATION_LEVEL, isolation);
                }
        );
        return template;
    }

    private void delay(Long delayMs){
        if (delayMs < 0){
            throw new InvalidRequestException(ErrorCode.INVALID_DELAY, delayMs);
        }

        try{
            Thread.sleep(delayMs);
        }catch (InterruptedException e){
            Thread.currentThread().interrupt();
            throw new BusinessException(ErrorCode.OPERATION_INTERRUPTED);
        }
    }

    @Override
    public Map<String , Object> salaryReport (
            Long departmentId,
            String isolation,
            long delayMs
    ){
        return transactionTemplate(isolation).execute(status -> {
            Double firstAvg = employeeRepository.findAverageSalaryByDepartmentId(departmentId);

            delay(delayMs);

            Double secondAvg =
                    employeeRepository.findAverageSalaryByDepartmentId(
                            departmentId
                    );

            Map<String, Object> result = new LinkedHashMap<>();

            result.put("firstAvg", firstAvg);
            result.put("secondAvg", secondAvg);
            result.put("isolation", isolation);

            return result;
        });
    }

    @Override
    public Map<String, Object> raiseSalary(
            Long employeeId,
            BigDecimal amount,
            String isolation,
            long delayMs
    ) {

        return transactionTemplate(isolation).execute(status -> {

            Employee employee = employeeRepository.findById(employeeId)
                    .orElseThrow(() -> new NotFoundException(ErrorCode.EMPLOYEE_NOT_FOUND, employeeId));

            BigDecimal oldSalary = employee.getSalary();

            delay(delayMs);

            employee.setSalary(oldSalary.add(amount));

            employeeRepository.saveAndFlush(employee);

            Map<String, Object> result = new LinkedHashMap<>();

            result.put("employeeId", employeeId);
            result.put("oldSalary", oldSalary);
            result.put("newSalary", employee.getSalary());
            result.put("isolation", isolation);

            return result;
        });
    }

    @Override
    public Map<String, Object> enrollCourse(
            Long courseId,
            Long studentId,
            String isolation,
            long delayMs
    ) {

        return transactionTemplate(isolation).execute(status -> {

            Course course = courseRepository.findById(courseId)
                    .orElseThrow(() -> new NotFoundException(ErrorCode.COURSE_NOT_FOUND, courseId));

            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new NotFoundException(ErrorCode.STUDENT_NOT_FOUND, studentId));

            if (studentRepository.existsByIdAndCoursesId(
                    studentId, courseId)) {

                throw new AlreadyExistsException(ErrorCode.STUDENT_ALREADY_ENROLLED, studentId, courseId);
            }

            long enrolledCount =
                    studentRepository.countByCoursesId(courseId);

            if (enrolledCount >= course.getCapacity()) {
                throw new BusinessException(ErrorCode.COURSE_FULL, courseId);
            }

            delay(delayMs);

            student.addCourse(course);

            studentRepository.saveAndFlush(student);

            Map<String, Object> result = new LinkedHashMap<>();

            result.put("courseId", courseId);
            result.put("studentId", studentId);
            result.put("enrolledBefore", enrolledCount);
            result.put("capacity", course.getCapacity());
            result.put("isolation", isolation);
            result.put("result", "ENROLLED");

            return result;
        });
    }

}