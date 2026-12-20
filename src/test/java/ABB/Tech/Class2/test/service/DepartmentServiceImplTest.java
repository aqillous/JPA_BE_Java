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
class DepartmentServiceImplTest {

    @Mock DepartmentRepository departmentRepository;
    @Mock DepartmentMapper departmentMapper;
    @InjectMocks DepartmentServiceImpl service;

    private final DepartmentRequest request = new DepartmentRequest("IT", "Baku", "+994501234567");

    @Test
    void create_newName_saves() {
        Department d = new Department();
        DepartmentResponse response = mock(DepartmentResponse.class);
        when(departmentRepository.existsByName("IT")).thenReturn(false);
        when(departmentMapper.toEntity(request)).thenReturn(d);
        when(departmentRepository.save(d)).thenReturn(d);
        when(departmentMapper.toResponse(d)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
    }

    @Test
    void create_duplicateName_throws() {
        when(departmentRepository.existsByName("IT")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(AlreadyExistsException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.DEPARTMENT_ALREADY_EXISTS);
        verify(departmentRepository, never()).save(any());
    }

    @Test
    void getDepartmentById_found() {
        Department d = new Department();
        DepartmentResponse response = mock(DepartmentResponse.class);
        when(departmentRepository.findByIdWithEmployees(1L)).thenReturn(Optional.of(d));
        when(departmentMapper.toResponse(d)).thenReturn(response);

        assertThat(service.getDepartmentById(1L)).isSameAs(response);
    }

    @Test
    void getDepartmentById_missing_throwsNotFound() {
        when(departmentRepository.findByIdWithEmployees(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getDepartmentById(1L))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.DEPARTMENT_NOT_FOUND);
    }

    @Test
    void getAllDepartments_mapsAll() {
        List<Department> list = List.of(new Department());
        List<DepartmentResponse> responses = List.of(mock(DepartmentResponse.class));
        when(departmentRepository.findAll()).thenReturn(list);
        when(departmentMapper.toResponseList(list)).thenReturn(responses);

        assertThat(service.getAllDepartments()).isSameAs(responses);
    }

    @Test
    void getDepartmentsWithoutEmployees_usesDedicatedQuery() {
        List<Department> list = List.of(new Department());
        List<DepartmentResponse> responses = List.of(mock(DepartmentResponse.class));
        when(departmentRepository.findAllWithoutEmployees()).thenReturn(list);
        when(departmentMapper.toResponseList(list)).thenReturn(responses);

        assertThat(service.getDepartmentsWithoutEmployees()).isSameAs(responses);
    }

    @Test
    void update_valid_updatesAndSaves() {
        Department d = new Department();
        DepartmentResponse response = mock(DepartmentResponse.class);
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(d));
        when(departmentRepository.existsByNameAndIdNot("IT", 1L)).thenReturn(false);
        when(departmentRepository.save(d)).thenReturn(d);
        when(departmentMapper.toResponse(d)).thenReturn(response);

        assertThat(service.update(request, 1L)).isSameAs(response);
        verify(departmentMapper).updateEntity(request, d);
    }

    @Test
    void update_missing_throwsNotFound() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(request, 1L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void update_nameTaken_throwsAlreadyExists() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(new Department()));
        when(departmentRepository.existsByNameAndIdNot("IT", 1L)).thenReturn(true);

        assertThatThrownBy(() -> service.update(request, 1L)).isInstanceOf(AlreadyExistsException.class);
        verify(departmentRepository, never()).save(any());
    }

    @Test
    void delete_emptyDepartment_deletes() {
        when(departmentRepository.existsById(1L)).thenReturn(true);
        when(departmentRepository.hasEmployees(1L)).thenReturn(false);

        service.delete(1L);

        verify(departmentRepository).deleteById(1L);
    }

    @Test
    void delete_missing_throwsNotFound() {
        when(departmentRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(1L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void delete_withEmployees_throwsBusiness() {
        when(departmentRepository.existsById(1L)).thenReturn(true);
        when(departmentRepository.hasEmployees(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.delete(1L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.DEPARTMENT_HAS_EMPLOYEES);
        verify(departmentRepository, never()).deleteById(any());
    }

    @Test
    void getAllByLocation_filtersByLocation() {
        List<Department> list = List.of(new Department());
        List<DepartmentResponse> responses = List.of(mock(DepartmentResponse.class));
        when(departmentRepository.findAllByLocation("Baku")).thenReturn(list);
        when(departmentMapper.toResponseList(list)).thenReturn(responses);

        assertThat(service.getAllByLocation("Baku")).isSameAs(responses);
    }
}