package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.request.BookRequest;
import ABB.Tech.Class2.test.response.BookResponse;

import java.math.BigDecimal;
import java.util.List;

public interface BookService {
    BookResponse create(BookRequest request);
    BookResponse getById(Long id);
    List<BookResponse> getAll(String title);
    List<BookResponse> getCheaperThan(BigDecimal price);
    BookResponse addAuthor(Long bookId, Long authorId);
    void removeAuthor(Long bookId, Long authorId);
    BookResponse getByIdFromCache(Long id);
    BookResponse update(BookRequest request, Long id);
}
