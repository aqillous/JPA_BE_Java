package ABB.Tech.Class2.test.repository;

import ABB.Tech.Class2.test.entity.AuthorBook;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AuthorBookRepository  extends JpaRepository<AuthorBook, Long> {

    boolean existsByAuthorIdAndBookId(Long authorId, Long bookId);
    Optional<AuthorBook> findByAuthorIdAndBookId(Long authorId, Long bookId);
    List<AuthorBook> findAllByBookId(Long bookId);
}
