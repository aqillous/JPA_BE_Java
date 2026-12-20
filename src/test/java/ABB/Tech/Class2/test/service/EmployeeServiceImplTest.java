package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.Department;
import ABB.Tech.Class2.test.entity.Employee;
import ABB.Tech.Class2.test.enums.AuditStatus;
import ABB.Tech.Class2.test.enums.ErrorCode;
import ABB.Tech.Class2.test.exception.AlreadyExistsException;
import ABB.Tech.Class2.test.exception.BusinessException;
import ABB.Tech.Class2.test.exception.InvalidRequestException;
import ABB.Tech.Class2.test.exception.NotFoundException;
import ABB.Tech.Class2.test.mapper.EmployeeMapper;
import ABB.Tech.Class2.test.repository.DepartmentRepository;
import ABB.Tech.Class2.test.repository.EmployeeRepository;
import ABB.Tech.Class2.test.request.EmployeeRequest;
import ABB.Tech.Class2.test.request.TransferRequest;
import ABB.Tech.Class2.test.response.EmployeeResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock EmployeeRepository employeeRepository;
    @Mock DepartmentRepository departmentRepository;
    @Mock EmployeeMapper employeeMapper;
    @Mock SalaryService salaryService;
    @Mock AuditLogService auditLogService;
    @InjectMocks EmployeeServiceImpl service;

    private final EmployeeRequest request = new EmployeeRequest("Aqil", "Safarli", new BigDecimal("1500.00"), 1L);

    private Department department(Long id) {
        Department d = new Department();
        d.setId(id);
        return d;
    }

    private Employee employee(Long id, Department d) {
        Employee e = new Employee();
        e.setId(id);
        e.setSalary(new BigDecimal("1000.00"));
        e.setDepartment(d);
        return e;
    }

    // ---------- create ----------

    @Test
    void create_valid_assignsDepartmentAndSaves() {
        Department d = department(1L);
        Employee e = new Employee();
        EmployeeResponse response = mock(EmployeeResponse.class);
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(d));
        when(employeeRepository.existsByNameAndSurnameAndDepartmentId("Aqil", "Safarli", 1L)).thenReturn(false);
        when(employeeMapper.toEntity(request)).thenReturn(e);
        when(employeeRepository.save(e)).thenReturn(e);
        when(employeeMapper.toResponse(e)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        assertThat(e.getDepartment()).isSameAs(d);
    }

    @Test
    void create_missingDepartment_throwsNotFound() {
        // NOTE: current code uses EMPLOYEE_NOT_FOUND here (likely meant DEPARTMENT_NOT_FOUND).
        when(departmentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.EMPLOYEE_NOT_FOUND);
    }

    @Test
    void create_duplicate_throwsAlreadyExists() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department(1L)));
        when(employeeRepository.existsByNameAndSurnameAndDepartmentId("Aqil", "Safarli", 1L)).thenReturn(true);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(AlreadyExistsException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.EMPLOYEE_ALREADY_EXISTS);
        verify(employeeRepository, never()).save(any());
    }

    // ---------- reads ----------

    @Test
    void getById_found() {
        Employee e = employee(1L, department(1L));
        EmployeeResponse response = mock(EmployeeResponse.class);
        when(employeeRepository.findByIdWithDepartment(1L)).thenReturn(Optional.of(e));
        when(employeeMapper.toResponse(e)).thenReturn(response);

        assertThat(service.getById(1L)).isSameAs(response);
    }

    @Test
    void getById_missing_throwsNotFound() {
        when(employeeRepository.findByIdWithDepartment(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(1L))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.EMPLOYEE_NOT_FOUND);
    }

    @Test
    void getByDepartmentId_existingDepartment() {
        List<Employee> list = List.of(new Employee());
        List<EmployeeResponse> responses = List.of(mock(EmployeeResponse.class));
        when(departmentRepository.existsById(1L)).thenReturn(true);
        when(employeeRepository.findAllByDepartmentIdWithDepartment(1L)).thenReturn(list);
        when(employeeMapper.toResponseList(list)).thenReturn(responses);

        assertThat(service.getByDepartmentId(1L)).isSameAs(responses);
    }

    @Test
    void getByDepartmentId_missingDepartment_throwsNotFound() {
        when(departmentRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> service.getByDepartmentId(1L))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.DEPARTMENT_NOT_FOUND);
    }

    @Test
    void getBySalaryRange_valid_queries() {
        BigDecimal min = new BigDecimal("500");
        BigDecimal max = new BigDecimal("2000");
        List<Employee> list = List.of(new Employee());
        List<EmployeeResponse> responses = List.of(mock(EmployeeResponse.class));
        when(employeeRepository.findBySalaryRangeWithDepartment(min, max)).thenReturn(list);
        when(employeeMapper.toResponseList(list)).thenReturn(responses);

        assertThat(service.getBySalaryRange(min, max)).isSameAs(responses);
    }

    @Test
    void getBySalaryRange_minGreaterThanMax_throwsInvalidRequest() {
        assertThatThrownBy(() -> service.getBySalaryRange(new BigDecimal("2000"), new BigDecimal("500")))
                .isInstanceOf(InvalidRequestException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.EMPLOYEE_SALARY_RANGE);
        verifyNoInteractions(employeeRepository);
    }

    @Test
    void getAverageSalary_returnsAverage() {
        when(departmentRepository.existsById(1L)).thenReturn(true);
        when(employeeRepository.findAverageSalaryByDepartmentId(1L)).thenReturn(1234.5);

        assertThat(service.getAverageSalaryByDepartmentId(1L)).isEqualTo(1234.5);
    }

    @Test
    void getAverageSalary_noEmployees_returnsZero() {
        when(departmentRepository.existsById(1L)).thenReturn(true);
        when(employeeRepository.findAverageSalaryByDepartmentId(1L)).thenReturn(null);

        assertThat(service.getAverageSalaryByDepartmentId(1L)).isEqualTo(0.0);
    }

    @Test
    void getAverageSalary_missingDepartment_throwsNotFound() {
        when(departmentRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> service.getAverageSalaryByDepartmentId(1L))
                .isInstanceOf(NotFoundException.class);
    }

    // ---------- update ----------

    @Test
    void update_sameDepartment_doesNotReloadDepartment() {
        Department d = department(1L);
        Employee e = employee(5L, d);
        EmployeeResponse response = mock(EmployeeResponse.class);
        when(employeeRepository.findByIdWithDepartment(5L)).thenReturn(Optional.of(e));
        when(employeeRepository.existsByNameAndSurnameAndDepartmentIdAndIdNot("Aqil", "Safarli", 1L, 5L))
                .thenReturn(false);
        when(employeeMapper.toResponse(e)).thenReturn(response);

        assertThat(service.update(request, 5L)).isSameAs(response);
        verify(departmentRepository, never()).findById(any());
        verify(employeeMapper).updateEntity(request, e);
        verify(employeeRepository).save(e);
    }

    @Test
    void update_differentDepartment_loadsAndAssignsIt() {
        Department newDept = department(1L);
        Employee e = employee(5L, department(2L));
        when(employeeRepository.findByIdWithDepartment(5L)).thenReturn(Optional.of(e));
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(newDept));
        when(employeeRepository.existsByNameAndSurnameAndDepartmentIdAndIdNot("Aqil", "Safarli", 1L, 5L))
                .thenReturn(false);

        service.update(request, 5L);

        assertThat(e.getDepartment()).isSameAs(newDept);
    }

    @Test
    void update_missingEmployee_throwsNotFound() {
        when(employeeRepository.findByIdWithDepartment(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(request, 5L))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.EMPLOYEE_NOT_FOUND);
    }

    @Test
    void update_missingTargetDepartment_throwsDepartmentNotFound() {
        when(employeeRepository.findByIdWithDepartment(5L)).thenReturn(Optional.of(employee(5L, department(2L))));
        when(departmentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(request, 5L))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.DEPARTMENT_NOT_FOUND);
    }

    @Test
    void update_duplicateInDepartment_throwsAlreadyExists() {
        when(employeeRepository.findByIdWithDepartment(5L)).thenReturn(Optional.of(employee(5L, department(1L))));
        when(employeeRepository.existsByNameAndSurnameAndDepartmentIdAndIdNot("Aqil", "Safarli", 1L, 5L))
                .thenReturn(true);

        assertThatThrownBy(() -> service.update(request, 5L)).isInstanceOf(AlreadyExistsException.class);
        verify(employeeRepository, never()).save(any());
    }

    // ---------- delete ----------

    @Test
    void delete_existing_deletes() {
        Employee e = employee(5L, department(1L));
        when(employeeRepository.findById(5L)).thenReturn(Optional.of(e));

        service.delete(5L);

        verify(employeeRepository).delete(e);
    }

    @Test
    void delete_missing_throwsNotFound() {
        when(employeeRepository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(5L)).isInstanceOf(NotFoundException.class);
    }

    // ---------- transfer ----------

    private final TransferRequest transfer = new TransferRequest(2L, new BigDecimal("10"));

    @Test
    void transfer_success_movesRaisesSavesAndLogsSuccess() {
        Department newDept = department(2L);
        Employee e = employee(5L, department(1L));
        EmployeeResponse response = mock(EmployeeResponse.class);
        when(employeeRepository.findById(5L)).thenReturn(Optional.of(e));
        when(departmentRepository.findById(2L)).thenReturn(Optional.of(newDept));
        when(employeeRepository.save(e)).thenReturn(e);
        when(employeeMapper.toResponse(e)).thenReturn(response);

        assertThat(service.transfer(5L, transfer)).isSameAs(response);

        assertThat(e.getDepartment()).isSameAs(newDept);
        verify(salaryService).raise(e, new BigDecimal("10"));
        verify(auditLogService).log(eq("EMPLOYEE_TRANSFER"), eq("Employee"), eq(5L),
                eq(AuditStatus.SUCCESS), anyString());
    }

    @Test
    void transfer_missingEmployee_throwsWithoutAuditEntry() {
        when(employeeRepository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.transfer(5L, transfer)).isInstanceOf(NotFoundException.class);
        verifyNoInteractions(auditLogService);
    }

    @Test
    void transfer_missingDepartment_logsFailureAndRethrows() {
        when(employeeRepository.findById(5L)).thenReturn(Optional.of(employee(5L, department(1L))));
        when(departmentRepository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.transfer(5L, transfer))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.DEPARTMENT_NOT_FOUND);
        verify(auditLogService).log(eq("EMPLOYEE_TRANSFER"), eq("Employee"), eq(5L),
                eq(AuditStatus.FAILED), anyString());
        verify(employeeRepository, never()).save(any());
    }

    @Test
    void transfer_salaryRaiseFails_logsFailureAndDoesNotSave() {
        when(employeeRepository.findById(5L)).thenReturn(Optional.of(employee(5L, department(1L))));
        when(departmentRepository.findById(2L)).thenReturn(Optional.of(department(2L)));
        doThrow(new BusinessException(ErrorCode.EMPLOYEE_SALARY_EXCEEDS_MAX))
                .when(salaryService).raise(any(Employee.class), any(BigDecimal.class));

        assertThatThrownBy(() -> service.transfer(5L, transfer))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.EMPLOYEE_SALARY_EXCEEDS_MAX);
        verify(auditLogService).log(eq("EMPLOYEE_TRANSFER"), eq("Employee"), eq(5L),
                eq(AuditStatus.FAILED), anyString());
        verify(employeeRepository, never()).save(any());
    }
}