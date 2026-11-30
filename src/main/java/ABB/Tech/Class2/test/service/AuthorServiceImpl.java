package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.Author;
import ABB.Tech.Class2.test.mapper.AuthorMapper;
import ABB.Tech.Class2.test.mapper.BookMapper;
import ABB.Tech.Class2.test.repository.AuthorRepository;
import ABB.Tech.Class2.test.repository.BookRepository;
import ABB.Tech.Class2.test.request.AuthorRequest;
import ABB.Tech.Class2.test.response.AuthorResponse;
import ABB.Tech.Class2.test.response.BookResponse;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthorServiceImpl implements AuthorService {

    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;
    private final AuthorMapper authorMapper;
    private final BookMapper bookMapper;

    @Override
    public AuthorResponse create(AuthorRequest request){
        if (authorRepository.existsByNameAndSurname(request.name(), request.surname())){
            throw new IllegalArgumentException("Author " + request.name() + " " + request.surname() + " already exists");
        }

        Author author = authorMapper.toEntity(request);
        return authorMapper.toResponse(authorRepository.save(author));
    }

    @Override
    public AuthorResponse getById(Long id) throws EntityNotFoundException {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Author with id " + id + " not found"));

        return authorMapper.toResponse(author);
    }

    @Override
    public List<AuthorResponse> getAll(String country){
        List<Author> authors = (country == null || country.isBlank())
                ? authorRepository.findAll()
                : authorRepository.findAllByCountry(country);

        return authorMapper.toResponseList(authors);
    }

    @Override
    public List<AuthorResponse> getAllWithoutBook(){
        return authorMapper.toResponseList(authorRepository.findAllWithoutBooks());
    }

    @Override
    public List<BookResponse> getAllByAuthorId(Long id){
        if (!authorRepository.existsById(id)){
            throw new EntityNotFoundException("Author with id " + id + " not found");
        }
        return bookMapper.toResponseList(bookRepository.findAllByAuthorId(id));
    }

    @Override
    public AuthorResponse update(AuthorRequest request, Long id){
        Author author = authorRepository.findById(id)
                .orElseThrow(()-> new EntityNotFoundException("Author with id " + id + " not found"));

        if(!authorRepository.existsByNameAndSurnameAndIdNot(request.name(), request.surname(), id)){
            throw new IllegalStateException("Author with name " + request.name() + " and surname " + request.surname() + " already exists");
        }

        authorMapper.updateAuthor(request, author);
        authorRepository.save(author);
        return authorMapper.toResponse(author);
    }

    @Override
    public void delete(Long id){
        if(!authorRepository.existsById(id)){
            throw new EntityNotFoundException("Author with id " + id + " not found");
        }

        authorRepository.deleteById(id);
    }


}
