package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.Author;
import ABB.Tech.Class2.test.entity.AuthorBook;
import ABB.Tech.Class2.test.entity.Book;
import ABB.Tech.Class2.test.enums.ErrorCode;
import ABB.Tech.Class2.test.exception.AlreadyExistsException;
import ABB.Tech.Class2.test.exception.NotFoundException;
import ABB.Tech.Class2.test.mapper.BookMapper;
import ABB.Tech.Class2.test.repository.AuthorBookRepository;
import ABB.Tech.Class2.test.repository.AuthorRepository;
import ABB.Tech.Class2.test.repository.BookRepository;
import ABB.Tech.Class2.test.request.BookRequest;
import ABB.Tech.Class2.test.response.BookResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceImplTest {

    @Mock BookRepository bookRepository;
    @Mock AuthorRepository authorRepository;
    @Mock AuthorBookRepository authorBookRepository;
    @Mock BookMapper bookMapper;
    @InjectMocks BookServiceImpl service;

    private final BookRequest request = new BookRequest("Khamsa", new BigDecimal("0.99"), 300);

    @Test
    void create_newTitle_saves() {
        Book entity = new Book();
        BookResponse response = mock(BookResponse.class);
        when(bookRepository.existsByTitle("Khamsa")).thenReturn(false);
        when(bookMapper.toEntity(request)).thenReturn(entity);
        when(bookRepository.save(entity)).thenReturn(entity);
        when(bookMapper.toResponse(entity)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
    }

    @Test
    void create_duplicateTitle_throws() {
        when(bookRepository.existsByTitle("Khamsa")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(AlreadyExistsException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.BOOK_ALREADY_EXISTS);
        verify(bookRepository, never()).save(any());
    }

    @Test
    void getById_found_returnsDetailResponse() {
        Book b = new Book();
        BookResponse response = mock(BookResponse.class);
        when(bookRepository.findByIdWithAuthors(1L)).thenReturn(Optional.of(b));
        when(bookMapper.toDetailResponse(b)).thenReturn(response);

        assertThat(service.getById(1L)).isSameAs(response);
    }

    @Test
    void getById_missing_throwsNotFound() {
        when(bookRepository.findByIdWithAuthors(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(1L))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.BOOK_NOT_FOUND);
    }

    @Test
    void getAll_blankTitle_returnsAll() {
        List<Book> books = List.of(new Book());
        List<BookResponse> responses = List.of(mock(BookResponse.class));
        when(bookRepository.findAll()).thenReturn(books);
        when(bookMapper.toResponseList(books)).thenReturn(responses);

        assertThat(service.getAll(" ")).isSameAs(responses);
        verify(bookRepository, never()).findAllByTitleContainingIgnoreCase(any());
    }

    @Test
    void getAll_withTitle_searchesByTitle() {
        List<Book> books = List.of(new Book());
        List<BookResponse> responses = List.of(mock(BookResponse.class));
        when(bookRepository.findAllByTitleContainingIgnoreCase("kha")).thenReturn(books);
        when(bookMapper.toResponseList(books)).thenReturn(responses);

        assertThat(service.getAll("kha")).isSameAs(responses);
    }

    @Test
    void getCheaperThan_usesPriceQuery() {
        BigDecimal price = new BigDecimal("20.00");
        List<Book> books = List.of(new Book());
        List<BookResponse> responses = List.of(mock(BookResponse.class));
        when(bookRepository.findAllByPriceLessThanEqualOrderByPriceAsc(price)).thenReturn(books);
        when(bookMapper.toResponseList(books)).thenReturn(responses);

        assertThat(service.getCheaperThan(price)).isSameAs(responses);
    }

    @Test
    void addAuthor_valid_savesLinkAndReturnsReloadedBook() {
        Book book = new Book();
        Author author = new Author();
        BookResponse response = mock(BookResponse.class);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(authorRepository.findById(2L)).thenReturn(Optional.of(author));
        when(authorBookRepository.existsByAuthorIdAndBookId(2L, 1L)).thenReturn(false);
        when(bookRepository.findByIdWithAuthors(1L)).thenReturn(Optional.of(book));
        when(bookMapper.toDetailResponse(book)).thenReturn(response);

        assertThat(service.addAuthor(1L, 2L)).isSameAs(response);

        ArgumentCaptor<AuthorBook> captor = ArgumentCaptor.forClass(AuthorBook.class);
        verify(authorBookRepository).save(captor.capture());
        assertThat(captor.getValue().getAuthor()).isSameAs(author);
        assertThat(captor.getValue().getBook()).isSameAs(book);
    }

    @Test
    void addAuthor_missingBook_throwsNotFound() {
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.addAuthor(1L, 2L))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.BOOK_NOT_FOUND);
    }

    @Test
    void addAuthor_missingAuthor_throwsNotFound() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(new Book()));
        when(authorRepository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.addAuthor(1L, 2L))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.AUTHOR_NOT_FOUND);
    }

    @Test
    void addAuthor_alreadyLinked_throwsIllegalState() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(new Book()));
        when(authorRepository.findById(2L)).thenReturn(Optional.of(new Author()));
        when(authorBookRepository.existsByAuthorIdAndBookId(2L, 1L)).thenReturn(true);

        assertThatThrownBy(() -> service.addAuthor(1L, 2L)).isInstanceOf(IllegalStateException.class);
        verify(authorBookRepository, never()).save(any());
    }

    @Test
    void removeAuthor_linked_deletesLink() {
        AuthorBook link = new AuthorBook();
        when(authorBookRepository.findByAuthorIdAndBookId(2L, 1L)).thenReturn(Optional.of(link));

        service.removeAuthor(1L, 2L);

        verify(authorBookRepository).delete(link);
    }

    @Test
    void removeAuthor_notLinked_throwsNotFound() {
        when(authorBookRepository.findByAuthorIdAndBookId(2L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.removeAuthor(1L, 2L))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.BOOK_AUTHOR_NOT_LINKED);
    }

    @Test
    void getByIdFromCache_found_returnsPlainResponse() {
        Book b = new Book();
        BookResponse response = mock(BookResponse.class);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(b));
        when(bookMapper.toResponse(b)).thenReturn(response);

        assertThat(service.getByIdFromCache(1L)).isSameAs(response);
    }

    @Test
    void getByIdFromCache_missing_throwsNotFound() {
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getByIdFromCache(1L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void update_valid_updatesAndSaves() {
        Book b = new Book();
        BookResponse response = mock(BookResponse.class);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(b));
        when(bookRepository.existsByTitleAndIdNot("Khamsa", 1L)).thenReturn(false);
        when(bookRepository.save(b)).thenReturn(b);
        when(bookMapper.toResponse(b)).thenReturn(response);

        assertThat(service.update(request, 1L)).isSameAs(response);
        verify(bookMapper).updateEntity(request, b);
    }

    @Test
    void update_missing_throwsNotFound() {
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(request, 1L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void update_titleUsedByAnotherBook_throwsAlreadyExists() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(new Book()));
        when(bookRepository.existsByTitleAndIdNot("Khamsa", 1L)).thenReturn(true);

        assertThatThrownBy(() -> service.update(request, 1L))
                .isInstanceOf(AlreadyExistsException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.BOOK_ALREADY_EXISTS);
        verify(bookRepository, never()).save(any());
    }
}