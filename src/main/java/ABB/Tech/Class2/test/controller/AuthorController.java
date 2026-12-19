package ABB.Tech.Class2.test.controller;

import ABB.Tech.Class2.test.request.AuthorRequest;
import ABB.Tech.Class2.test.response.AuthorResponse;
import ABB.Tech.Class2.test.response.BookResponse;
import ABB.Tech.Class2.test.service.AuthorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Author", description = "Manage authors and look up their books")
@RestController
@RequiredArgsConstructor
@RequestMapping("/authors")
public class AuthorController {

    private final AuthorService authorService;

    @Operation(summary = "Create an author",
            description = "Returns 400 (ERR-1000) if the body is invalid, 409 (ERR-2401) if the author already exists.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AuthorResponse createAuthor(@RequestBody @Valid AuthorRequest request) {
        return authorService.create(request);
    }

    @Operation(summary = "Get an author by id",
            description = "Returns 404 (ERR-2400) if the author does not exist.")
    @GetMapping("/{id}")
    public AuthorResponse getAuthorById(@PathVariable Long id) {
        return authorService.getById(id);
    }

    @Operation(summary = "List authors",
            description = "Returns all authors, or only those from the given country.")
    @GetMapping
    public List<AuthorResponse> getAllAuthors(@RequestParam(required = false) String country) {
        return authorService.getAll(country);
    }

    @Operation(summary = "List authors without books", description = "Returns authors that have no books.")
    @GetMapping("/without-books")
    public List<AuthorResponse> getAllAuthorsWithoutBook(){
        return authorService.getAllWithoutBook();
    }

    @Operation(summary = "List an author's books",
            description = "Returns 404 (ERR-2400) if the author does not exist.")
    @GetMapping("/{id}/books")
    public List<BookResponse> getAllBooksByAuthor(@PathVariable Long id){
        return authorService.getAllByAuthorId(id);
    }

    @Operation(summary = "Update an author",
            description = "Returns 404 (ERR-2400) if the author does not exist, 409 (ERR-2401) if the name is taken, "
                    + "400 (ERR-1000) if the body is invalid.")
    @PutMapping("/{id}")
    public AuthorResponse updateAuthor(@PathVariable Long id, @RequestBody @Valid AuthorRequest request) {
        return authorService.update(request , id);
    }

    @Operation(summary = "Delete an author",
            description = "Returns 404 (ERR-2400) if the author does not exist.")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public void deleteAuthor(@PathVariable Long id) {
        authorService.delete(id);
    }
}