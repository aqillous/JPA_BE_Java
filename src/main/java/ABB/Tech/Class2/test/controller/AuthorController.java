package ABB.Tech.Class2.test.controller;

import ABB.Tech.Class2.test.request.AuthorRequest;
import ABB.Tech.Class2.test.response.AuthorResponse;
import ABB.Tech.Class2.test.response.BookResponse;
import ABB.Tech.Class2.test.service.AuthorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/authors")
public class AuthorController {

    private final AuthorService authorService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AuthorResponse createAuthor(@RequestBody @Valid AuthorRequest request) {
        return authorService.create(request);
    }

    @GetMapping("/{id}")
    public AuthorResponse getAuthorById(@PathVariable Long id) {
        return authorService.getById(id);
    }

    @GetMapping
    public List<AuthorResponse> getAllAuthors(@RequestParam(required = false) String country) {
        return authorService.getAll(country);
    }

    @GetMapping("/without-books")
    public List<AuthorResponse> getAllAuthorsWithoutBook(){
        return authorService.getAllWithoutBook();
    }

    @GetMapping("/{id}/books")
    public List<BookResponse> getAllBooksByAuthor(@PathVariable Long id){
        return authorService.getAllByAuthorId(id);
    }

    @PutMapping("/{id}")
    public AuthorResponse updateAuthor(@PathVariable Long id, @RequestBody @Valid AuthorRequest request) {
        return authorService.update(request , id);
    }

    @DeleteMapping("/{id}")
    public void deleteAuthor(@PathVariable Long id) {
        authorService.delete(id);
    }
}
