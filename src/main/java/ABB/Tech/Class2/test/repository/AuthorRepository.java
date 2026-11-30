package ABB.Tech.Class2.test.repository;

import ABB.Tech.Class2.test.entity.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuthorRepository extends JpaRepository<Author, Long> {
    boolean existsByNameAndSurname(String name, String surname);
    boolean existsByNameAndSurnameAndIdNot(String name, String surname, Long id);
    List<Author> findAllByCountry(String country);

    @Query("SELECT a FROM Author a WHERE a.authorBooks IS EMPTY")
    List<Author> findAllWithoutBooks();
}
