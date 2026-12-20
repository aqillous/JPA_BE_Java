package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.Author;
import ABB.Tech.Class2.test.enums.ErrorCode;
import ABB.Tech.Class2.test.exception.AlreadyExistsException;
import ABB.Tech.Class2.test.exception.NotFoundException;
import ABB.Tech.Class2.test.mapper.AuthorMapper;
import ABB.Tech.Class2.test.mapper.BookMapper;
import ABB.Tech.Class2.test.repository.AuthorRepository;
import ABB.Tech.Class2.test.repository.BookRepository;
import ABB.Tech.Class2.test.request.AuthorRequest;
import ABB.Tech.Class2.test.response.AuthorResponse;
import ABB.Tech.Class2.test.response.BookResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthorServiceImplTest {

    @Mock AuthorRepository authorRepository;
    @Mock BookRepository bookRepository;
    @Mock AuthorMapper authorMapper;
    @Mock BookMapper bookMapper;
    @InjectMocks AuthorServiceImpl service;

    private final AuthorRequest request = new AuthorRequest("Nizami", "Ganjavi", "Azerbaijan");

    @Test
    void create_newAuthor_savesAndReturnsResponse() {
        Author entity = new Author();
        AuthorResponse response = mock(AuthorResponse.class);
        when(authorRepository.existsByNameAndSurname("Nizami", "Ganjavi")).thenReturn(false);
        when(authorMapper.toEntity(request)).thenReturn(entity);
        when(authorRepository.save(entity)).thenReturn(entity);
        when(authorMapper.toResponse(entity)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
    }

    @Test
    void create_duplicate_throwsAlreadyExists() {
        when(authorRepository.existsByNameAndSurname("Nizami", "Ganjavi")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(AlreadyExistsException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.AUTHOR_ALREADY_EXISTS);
        verify(authorRepository, never()).save(any());
    }

    @Test
    void getById_found_returnsResponse() {
        Author a = new Author();
        AuthorResponse response = mock(AuthorResponse.class);
        when(authorRepository.findById(1L)).thenReturn(Optional.of(a));
        when(authorMapper.toResponse(a)).thenReturn(response);

        assertThat(service.getById(1L)).isSameAs(response);
    }

    @Test
    void getById_missing_throwsNotFound() {
        when(authorRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(1L))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.AUTHOR_NOT_FOUND);
    }

    @Test
    void getAll_blankCountry_returnsEverything() {
        List<Author> authors = List.of(new Author());
        List<AuthorResponse> responses = List.of(mock(AuthorResponse.class));
        when(authorRepository.findAll()).thenReturn(authors);
        when(authorMapper.toResponseList(authors)).thenReturn(responses);

        assertThat(service.getAll("  ")).isSameAs(responses);
        assertThat(service.getAll(null)).isSameAs(responses);
        verify(authorRepository, never()).findAllByCountry(any());
    }

    @Test
    void getAll_withCountry_filters() {
        List<Author> authors = List.of(new Author());
        List<AuthorResponse> responses = List.of(mock(AuthorResponse.class));
        when(authorRepository.findAllByCountry("Azerbaijan")).thenReturn(authors);
        when(authorMapper.toResponseList(authors)).thenReturn(responses);

        assertThat(service.getAll("Azerbaijan")).isSameAs(responses);
        verify(authorRepository, never()).findAll();
    }

    @Test
    void getAllWithoutBook_usesDedicatedQuery() {
        List<Author> authors = List.of(new Author());
        List<AuthorResponse> responses = List.of(mock(AuthorResponse.class));
        when(authorRepository.findAllWithoutBooks()).thenReturn(authors);
        when(authorMapper.toResponseList(authors)).thenReturn(responses);

        assertThat(service.getAllWithoutBook()).isSameAs(responses);
    }

    @Test
    void getAllByAuthorId_existingAuthor_returnsBooks() {
        var books = List.of(new ABB.Tech.Class2.test.entity.Book());
        List<BookResponse> responses = List.of(mock(BookResponse.class));
        when(authorRepository.existsById(1L)).thenReturn(true);
        when(bookRepository.findAllByAuthorId(1L)).thenReturn(books);
        when(bookMapper.toResponseList(books)).thenReturn(responses);

        assertThat(service.getAllByAuthorId(1L)).isSameAs(responses);
    }

    @Test
    void getAllByAuthorId_missingAuthor_throwsNotFound() {
        when(authorRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> service.getAllByAuthorId(1L)).isInstanceOf(NotFoundException.class);
        verifyNoInteractions(bookRepository);
    }

    @Test
    void update_valid_updatesSavesAndMaps() {
        Author a = new Author();
        AuthorResponse response = mock(AuthorResponse.class);
        when(authorRepository.findById(1L)).thenReturn(Optional.of(a));
        when(authorRepository.existsByNameAndSurnameAndIdNot("Nizami", "Ganjavi", 1L)).thenReturn(false);
        when(authorMapper.toResponse(a)).thenReturn(response);

        assertThat(service.update(request, 1L)).isSameAs(response);
        verify(authorMapper).updateAuthor(request, a);
        verify(authorRepository).save(a);
    }

    @Test
    void update_missing_throwsNotFound() {
        when(authorRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(request, 1L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void update_nameTakenByAnotherAuthor_throwsAlreadyExists() {
        when(authorRepository.findById(1L)).thenReturn(Optional.of(new Author()));
        when(authorRepository.existsByNameAndSurnameAndIdNot("Nizami", "Ganjavi", 1L)).thenReturn(true);

        assertThatThrownBy(() -> service.update(request, 1L))
                .isInstanceOf(AlreadyExistsException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.AUTHOR_ALREADY_EXISTS);
        verify(authorRepository, never()).save(any());
    }

    @Test
    void delete_existing_deletes() {
        when(authorRepository.existsById(1L)).thenReturn(true);

        service.delete(1L);

        verify(authorRepository).deleteById(1L);
    }

    @Test
    void delete_missing_throwsNotFound() {
        when(authorRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(1L)).isInstanceOf(NotFoundException.class);
        verify(authorRepository, never()).deleteById(any());
    }
}