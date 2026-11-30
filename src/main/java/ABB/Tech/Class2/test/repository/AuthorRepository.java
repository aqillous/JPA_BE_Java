package ABB.Tech.Class2.test.repository;

import ABB.Tech.Class2.test.entity.Author;
import jakarta.persistence.QueryHint;
import org.hibernate.jpa.HibernateHints;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuthorRepository extends JpaRepository<Author, Long> {
    boolean existsByNameAndSurname(String name, String surname);
    boolean existsByNameAndSurnameAndIdNot(String name, String surname, Long id);

    @QueryHints(
            @QueryHint(
                    name = HibernateHints.HINT_CACHEABLE,
                    value = "true"
            )
    )
    List<Author> findAllByCountry(String country);

    @Query("SELECT a FROM Author a WHERE a.authorBooks IS EMPTY")
    List<Author> findAllWithoutBooks();
}
