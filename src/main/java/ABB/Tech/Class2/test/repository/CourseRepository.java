package ABB.Tech.Class2.test.repository;

import ABB.Tech.Class2.test.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {
    boolean existsByTitle(String title);
    boolean existsByTitleAndIdNot(String title, Long id);
    Optional<Course> findByTitle(String title);
    List<Course> findAllByStudentsId(Long studentId);

    @Modifying
    @Query("UPDATE Course c SET c.teacher = :teacher WHERE c.id = :id")
    int bulkUpdateTeacher(
            @Param("id") Long id,
            @Param("teacher") String teacher
    );
}
