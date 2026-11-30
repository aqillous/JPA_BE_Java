package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.request.AuthorRequest;
import ABB.Tech.Class2.test.response.AuthorResponse;
import ABB.Tech.Class2.test.response.BookResponse;

import java.util.List;

public interface AuthorService {
    AuthorResponse create(AuthorRequest request);
    AuthorResponse getById(Long id);
    List<AuthorResponse> getAll(String country);
    List<AuthorResponse> getAllWithoutBook();
    List<BookResponse> getAllByAuthorId(Long id);
    AuthorResponse update(AuthorRequest request, Long id);
    void delete(Long id);
}
