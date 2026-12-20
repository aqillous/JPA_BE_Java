package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.Department;
import ABB.Tech.Class2.test.entity.Employee;
import ABB.Tech.Class2.test.enums.AuditStatus;
import ABB.Tech.Class2.test.enums.ErrorCode;
import ABB.Tech.Class2.test.exception.AlreadyExistsException;
import ABB.Tech.Class2.test.exception.InvalidRequestException;
import ABB.Tech.Class2.test.exception.NotFoundException;
import ABB.Tech.Class2.test.mapper.EmployeeMapper;
import ABB.Tech.Class2.test.repository.AuditLogRepository;
import ABB.Tech.Class2.test.repository.DepartmentRepository;
import ABB.Tech.Class2.test.repository.EmployeeRepository;
import ABB.Tech.Class2.test.request.DepartmentRequest;
import ABB.Tech.Class2.test.request.EmployeeRequest;
import ABB.Tech.Class2.test.request.TransferRequest;
import ABB.Tech.Class2.test.response.DepartmentResponse;
import ABB.Tech.Class2.test.response.EmployeeResponse;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeMapper employeeMapper;

    private final SalaryService salaryService;
    private final AuditLogService auditLogService;

    @Override
    public EmployeeResponse create(EmployeeRequest request){
        Department department = departmentRepository.findById(request.departmentId())
                .orElseThrow(() -> new NotFoundException(ErrorCode.DEPARTMENT_NOT_FOUND, request.departmentId()));
        if(employeeRepository.existsByNameAndSurnameAndDepartmentId(
                request.name(),
                request.surname(),
                request.departmentId())){
            throw new AlreadyExistsException(
                    ErrorCode.EMPLOYEE_ALREADY_EXISTS,
                    request.name() ,
                    request.surname(),
                    request.departmentId()
            );
        }
        Employee employee = employeeMapper.toEntity(request);
        employee.setDepartment(department);
        return employeeMapper.toResponse(employeeRepository.save(employee));
    }

    @Override
    public EmployeeResponse getById(Long id){
        Employee employee = employeeRepository.findByIdWithDepartment(id)
                .orElseThrow(() -> new NotFoundException(ErrorCode.EMPLOYEE_NOT_FOUND, id));
        return employeeMapper.toResponse(employee);
    }

    @Override
    public List<EmployeeResponse> getByDepartmentId(Long departmentId){
        if(!departmentRepository.existsById(departmentId)){
            throw new NotFoundException(ErrorCode.DEPARTMENT_NOT_FOUND, departmentId);
        }
        return employeeMapper.toResponseList(
                employeeRepository.findAllByDepartmentIdWithDepartment(departmentId)
        );
    }

    @Override
    public List<EmployeeResponse> getBySalaryRange(BigDecimal min , BigDecimal max){
        if(min.compareTo(max) > 0){
            throw new InvalidRequestException(ErrorCode.EMPLOYEE_SALARY_RANGE, min, max);
        }
        return employeeMapper.toResponseList(
                employeeRepository.findBySalaryRangeWithDepartment(min, max)
        );
    }

    @Override
    public Double getAverageSalaryByDepartmentId(Long departmentId){
        if (!departmentRepository.existsById(departmentId)) {
            throw new NotFoundException(ErrorCode.DEPARTMENT_NOT_FOUND, departmentId);
        }

        Double average = employeeRepository.findAverageSalaryByDepartmentId(departmentId);
        return average == null ? 0 : average;
    }

    @Override
    public EmployeeResponse update(EmployeeRequest request, Long id){
        Employee employee = employeeRepository.findByIdWithDepartment(id)
                .orElseThrow(() -> new NotFoundException(ErrorCode.EMPLOYEE_NOT_FOUND, id));

        Department department = employee.getDepartment();
        if(!department.getId().equals(request.departmentId())){
            department = departmentRepository.findById(request.departmentId())
                    .orElseThrow(() ->
                            new NotFoundException(ErrorCode.DEPARTMENT_NOT_FOUND, request.departmentId()));
        }
        if(employeeRepository.existsByNameAndSurnameAndDepartmentIdAndIdNot(
                request.name(), request.surname(),
                department.getId(), id)){
            throw new AlreadyExistsException(
                    ErrorCode.EMPLOYEE_ALREADY_EXISTS,
                    request.name() ,
                    request.surname(),
                    department.getId()
            );
        }

        employeeMapper.updateEntity(request , employee);
        employee.setDepartment(department);
        employeeRepository.save(employee);
        return employeeMapper.toResponse(employee);
    }

    @Override
    public void delete(Long id){
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(ErrorCode.EMPLOYEE_NOT_FOUND, id));

        employeeRepository.delete(employee);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRED)
    public EmployeeResponse transfer(Long id, TransferRequest transferRequest){

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(ErrorCode.EMPLOYEE_NOT_FOUND, id));

        try {
            Department newDepartment =
                    departmentRepository.findById(transferRequest.departmentId())
                            .orElseThrow(() ->
                                    new NotFoundException(
                                            ErrorCode.DEPARTMENT_NOT_FOUND,
                                            transferRequest.departmentId()
                                    )
                            );

            Long oldDepartmentId = employee.getDepartment().getId();

            employee.setDepartment(newDepartment);

            salaryService.raise(employee, transferRequest.raisePercent());

            Employee saved = employeeRepository.save(employee);

            auditLogService.log(
                    "EMPLOYEE_TRANSFER",
                    "Employee",
                    id,
                    AuditStatus.SUCCESS,
                    "Employee with id " + id + " transferred to department with id " + newDepartment.getId()
            );

            return employeeMapper.toResponse(saved);

        }catch (RuntimeException e){
            auditLogService.log(
                    "EMPLOYEE_TRANSFER",
                    "Employee",
                    id,
                    AuditStatus.FAILED,
                    e.getMessage()
            );
            throw e;
        }
    }

}
