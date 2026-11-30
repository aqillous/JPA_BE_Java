package ABB.Tech.Class2.test.repository;

import ABB.Tech.Class2.test.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByIdAndCoursesId(Long id, Long courseId);
    List<Student> findAllByCoursesId(Long courseId);
    Long countByCoursesId(Long courseId);

    @Query("SELECT s FROM Student s LEFT JOIN FETCH s.courses WHERE s.id = :id")
    Optional<Student> findByIdWithCourses(@Param("id") Long id);

    @Query("SELECT s FROM Student s WHERE s.courses IS EMPTY")
    List<Student> findAllWithoutCourses();

    @Query("SELECT DISTINCT s FROM Student s JOIN FETCH s.courses " +
            "WHERE s.id IN (SELECT s2.id FROM Student s2 JOIN s2.courses c2 WHERE c2.id = :courseId)")
    List<Student> findAllByCourseIdWithCourses(@Param("courseId") Long courseId);




}
