package ABB.Tech.Class2.test.repository;

import ABB.Tech.Class2.test.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {
    boolean existsByTitle(String title);
    boolean existsByTitleAndIdNot(String title, Long id);
    Optional<Course> findByTitle(String title);
    List<Course> findAllByStudentsId(Long studentId);
}
