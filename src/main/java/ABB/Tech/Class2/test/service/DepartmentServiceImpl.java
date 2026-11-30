package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.Department;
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
            throw new IllegalArgumentException("Department with name " + request.name() + " already exists");
        }
        Department department = departmentMapper.toEntity(request);
        return departmentMapper.toResponse(departmentRepository.save(department));
    }

    @Override
    public DepartmentResponse getDepartmentById(Long id){
        Department department = departmentRepository.findByIdWithEmployees(id)
                .orElseThrow(() -> new IllegalArgumentException("Department with id " + id + " not found"));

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
                .orElseThrow(() -> new EntityNotFoundException("Department with id " + id + " not found"));

        if(departmentRepository.existsByNameAndIdNot(request.name() , id)){
            throw new IllegalArgumentException("Department with name " + request.name() + "already exists");
        }

        departmentMapper.updateEntity(request , department);
        return departmentMapper.toResponse(departmentRepository.save(department));
    }

    @Override
    public void delete(Long id){
        if(!departmentRepository.existsById(id)){
            throw new EntityNotFoundException("Department with id " + id + " not found");
        }
        if(departmentRepository.hasEmployees(id)){
            throw new IllegalStateException("Department with id " + id + " has employees and cannot be deleted");
        }
        departmentRepository.deleteById(id);
    }

    @Override
    public List<DepartmentResponse> getAllByLocation(String location) {
        return departmentMapper.toResponseList(departmentRepository.findAllByLocation(location));
    }
}
