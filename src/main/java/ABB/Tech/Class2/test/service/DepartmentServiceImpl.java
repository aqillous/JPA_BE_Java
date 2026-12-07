package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.Department;
import ABB.Tech.Class2.test.enums.ErrorCode;
import ABB.Tech.Class2.test.exception.AlreadyExistsException;
import ABB.Tech.Class2.test.exception.BusinessException;
import ABB.Tech.Class2.test.exception.NotFoundException;
import ABB.Tech.Class2.test.mapper.DepartmentMapper;
import ABB.Tech.Class2.test.repository.DepartmentRepository;
import ABB.Tech.Class2.test.request.DepartmentRequest;
import ABB.Tech.Class2.test.response.DepartmentResponse;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final DepartmentMapper departmentMapper;

    @Override
    public DepartmentResponse create(DepartmentRequest request){
        if(departmentRepository.existsByName(request.name())){
            throw new AlreadyExistsException(ErrorCode.DEPARTMENT_ALREADY_EXISTS , request.name());
        }
        Department department = departmentMapper.toEntity(request);
        return departmentMapper.toResponse(departmentRepository.save(department));
    }

    @Override
    public DepartmentResponse getDepartmentById(Long id){
        Department department = departmentRepository.findByIdWithEmployees(id)
                .orElseThrow(() -> new NotFoundException(ErrorCode.DEPARTMENT_NOT_FOUND, id));

        return departmentMapper.toResponse(department);
    }

    @Override
    public List<DepartmentResponse> getAllDepartments(){
        return departmentMapper.toResponseList(departmentRepository.findAll());
    }

    @Override
    public List<DepartmentResponse> getDepartmentsWithoutEmployees(){
        return departmentMapper.toResponseList(departmentRepository.findAllWithoutEmployees());
    }

    @Override
    public DepartmentResponse update(DepartmentRequest request, Long id){
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(ErrorCode.DEPARTMENT_NOT_FOUND, id));

        if(departmentRepository.existsByNameAndIdNot(request.name() , id)){
            throw new AlreadyExistsException(ErrorCode.DEPARTMENT_ALREADY_EXISTS , request.name());
        }

        departmentMapper.updateEntity(request , department);
        return departmentMapper.toResponse(departmentRepository.save(department));
    }

    @Override
    public void delete(Long id){
        if(!departmentRepository.existsById(id)){
            throw new NotFoundException(ErrorCode.DEPARTMENT_NOT_FOUND, id);
        }
        if(departmentRepository.hasEmployees(id)){
            throw new BusinessException(ErrorCode.DEPARTMENT_HAS_EMPLOYEES, id);
        }
        departmentRepository.deleteById(id);
    }

    @Override
    public List<DepartmentResponse> getAllByLocation(String location) {
        return departmentMapper.toResponseList(departmentRepository.findAllByLocation(location));
    }
}
