package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.Author;
import ABB.Tech.Class2.test.entity.AuthorBook;
import ABB.Tech.Class2.test.entity.Book;
import ABB.Tech.Class2.test.mapper.BookMapper;
import ABB.Tech.Class2.test.repository.AuthorBookRepository;
import ABB.Tech.Class2.test.repository.AuthorRepository;
import ABB.Tech.Class2.test.repository.BookRepository;
import ABB.Tech.Class2.test.request.BookRequest;
import ABB.Tech.Class2.test.response.BookResponse;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final AuthorBookRepository authorBookRepository;
    private final BookMapper bookMapper;

    @Override
    public BookResponse create(BookRequest request){
        if(bookRepository.existsByTitle(request.title())){
            throw new EntityNotFoundException("Book with title " + request.title() + " already exists");
        }

        Book book = bookMapper.toEntity(request);
        return bookMapper.toResponse(bookRepository.save(book));
    }

    @Override
    public BookResponse getById(Long id){
        Book book = bookRepository.findByIdWithAuthors(id).
                orElseThrow(() -> new EntityNotFoundException("Book not found with id " + id));

        return bookMapper.toDetailResponse(book);
    }

    @Override
    public List<BookResponse> getAll(String title){
        List<Book> books = (title == null || title.isBlank())
                ? bookRepository.findAll()
                : bookRepository.findAllByTitleContainingIgnoreCase(title);

        return bookMapper.toResponseList(books);
    }

    @Override
    public List<BookResponse> getCheaperThan(BigDecimal price){
        return bookMapper.toResponseList(bookRepository.findAllByPriceLessThanEqualOrderByPriceAsc(price));
    }

    @Override
    public BookResponse addAuthor(Long bookId, Long authorId){
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new EntityNotFoundException("Book not found with id " + bookId));
        Author author = authorRepository.findById(authorId)
                .orElseThrow(() -> new EntityNotFoundException("Author not found with id " + authorId)) ;
        if (authorBookRepository.existsByAuthorIdAndBookId(authorId, bookId)){
            throw new IllegalStateException("Author already associated with this book");
        }
        AuthorBook link = new AuthorBook();
        link.setAuthor(author);
        link.setBook(book);
        authorBookRepository.save(link);

        Book updated = bookRepository.findByIdWithAuthors(bookId)
                .orElseThrow(() -> new EntityNotFoundException("Book not found with id " + bookId));
        return bookMapper.toDetailResponse(updated);
    }

    @Override
    public void removeAuthor(Long bookId, Long authorId) {
        AuthorBook link = authorBookRepository.findByAuthorIdAndBookId(authorId, bookId)
                .orElseThrow(() -> new EntityNotFoundException("Author " + authorId + " is not linked to book " + bookId));

        authorBookRepository.delete(link);
    }
    @Override
    public BookResponse getByIdFromCache(Long id) {

        Book book = bookRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Book not found: " + id));

        return bookMapper.toResponse(book);
    }

    @Override
    public BookResponse update(BookRequest request, Long id) {

        Book book = bookRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Book not found: " + id));

        if (bookRepository.existsByTitleAndIdNot(request.title(), id)) {
            throw new IllegalArgumentException(
                    "Book with title " + request.title() + " already exists"
            );
        }

        bookMapper.updateEntity(request, book);

        return bookMapper.toResponse(bookRepository.save(book));
    }
}
