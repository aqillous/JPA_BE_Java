package ABB.Tech.Class2.test.repository;

import ABB.Tech.Class2.test.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    boolean existsByNameAndSurnameAndDepartmentId(String name, String surname, Long departmentId);
    boolean existsByNameAndSurnameAndDepartmentIdAndIdNot(String name, String surname, Long departmentId, Long id);
    List<Employee> findAllBySalaryBetween(BigDecimal min, BigDecimal max);



    @Query("SELECT e FROM Employee e JOIN FETCH e.department WHERE e.id = :id")
    Optional<Employee> findByIdWithDepartment(@Param("id") Long id);

    @Query("SELECT e FROM Employee e JOIN FETCH e.department WHERE e.department.id = :departmentId")
    List<Employee> findAllByDepartmentIdWithDepartment(@Param("departmentId") Long departmentId);

    @Query("SELECT e FROM Employee e JOIN FETCH e.department WHERE e.salary BETWEEN :min AND :max")
    List<Employee> findBySalaryRangeWithDepartment(@Param("min") BigDecimal min, @Param("max") BigDecimal max);

    @Query("SELECT AVG(e.salary) FROM Employee e WHERE e.department.id = :departmentId")
    Double findAverageSalaryByDepartmentId(@Param("departmentId") Long departmentId);

}
