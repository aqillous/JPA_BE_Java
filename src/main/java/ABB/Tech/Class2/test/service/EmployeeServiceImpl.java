package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.Department;
import ABB.Tech.Class2.test.entity.Employee;
import ABB.Tech.Class2.test.enums.AuditStatus;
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
                .orElseThrow(() ->
                        new EntityNotFoundException("Department with id " + request.departmentId() + " not found"));
        if(employeeRepository.existsByNameAndSurnameAndDepartmentId(request.name(), request.surname(), request.departmentId())){
            throw new IllegalArgumentException(
                    "Employee with name " + request.name() +
                            " and surname " + request.surname() +
                            " already exists in department with id " + request.departmentId());
        }
        Employee employee = employeeMapper.toEntity(request);
        employee.setDepartment(department);
        return employeeMapper.toResponse(employeeRepository.save(employee));
    }

    @Override
    public EmployeeResponse getById(Long id){
        Employee employee = employeeRepository.findByIdWithDepartment(id)
                .orElseThrow(() -> new EntityNotFoundException("Employee with id " + id + " not found"));
        return employeeMapper.toResponse(employee);
    }

    @Override
    public List<EmployeeResponse> getByDepartmentId(Long departmentId){
        if(!departmentRepository.existsById(departmentId)){
            throw new EntityNotFoundException("Department with id " + departmentId + " not found");
        }
        return employeeMapper.toResponseList(
                employeeRepository.findAllByDepartmentIdWithDepartment(departmentId)
        );
    }

    @Override
    public List<EmployeeResponse> getBySalaryRange(BigDecimal min , BigDecimal max){
        if(min.compareTo(max) > 0){
            throw new IllegalArgumentException("min (" + min + ") cannot be greater than max (" + max + ")");
        }
        return employeeMapper.toResponseList(
                employeeRepository.findBySalaryRangeWithDepartment(min, max)
        );
    }

    @Override
    public Double getAverageSalaryByDepartmentId(Long departmentId){
        if (!departmentRepository.existsById(departmentId)) {
            throw new EntityNotFoundException("Department with id " + departmentId + " not found");
        }

        Double average = employeeRepository.findAverageSalaryByDepartmentId(departmentId);
        return average == null ? 0 : average;
    }

    @Override
    public EmployeeResponse update(EmployeeRequest request, Long id){
        Employee employee = employeeRepository.findByIdWithDepartment(id)
                .orElseThrow(() -> new EntityNotFoundException("Employee with id " + id + " not found"));

        Department department = employee.getDepartment();
        if(!department.getId().equals(request.departmentId())){
            department = departmentRepository.findById(request.departmentId())
                    .orElseThrow(() ->
                            new EntityNotFoundException("Department with id " + request.departmentId() + " not found"));
        }
        if(employeeRepository.existsByNameAndSurnameAndDepartmentIdAndIdNot(
                request.name(), request.surname(),
                department.getId(), id)){
            throw new IllegalArgumentException("Employee " + request.name() + " " + request.surname()
                    + " already exists in this department");
        }

        employeeMapper.updateEntity(request , employee);
        employee.setDepartment(department);
        employeeRepository.save(employee);
        return employeeMapper.toResponse(employee);
    }

    @Override
    public void delete(Long id){
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Employee with id " + id + " not found"));

        employeeRepository.delete(employee);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRED)
    public EmployeeResponse transfer(Long id, TransferRequest transferRequest){

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Employee with id " + id + " not found"));

        try {
            Department newDepartment =
                    departmentRepository.findById(transferRequest.departmentId())
                            .orElseThrow(() ->
                                    new EntityNotFoundException(
                                            "Department with id " + transferRequest.departmentId()
                                    ));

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
