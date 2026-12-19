package ABB.Tech.Class2.test.controller;

import ABB.Tech.Class2.test.request.BookRequest;
import ABB.Tech.Class2.test.response.BookResponse;
import ABB.Tech.Class2.test.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Tag(name = "Book", description = "Manage books and link them to authors")
@RestController
@RequiredArgsConstructor
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;

    @Operation(summary = "Create a book",
            description = "Returns 400 (ERR-1000) if the body is invalid, 409 (ERR-2501) if the title already exists.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookResponse createBook(@RequestBody @Valid BookRequest request){
        return bookService.create(request);
    }

    @Operation(summary = "Get a book by id",
            description = "Returns the book with its authors. Returns 404 (ERR-2500) if it does not exist.")
    @GetMapping("/{id}")
    public BookResponse getBookById(@PathVariable Long id) {
        return bookService.getById(id);
    }

    @Operation(summary = "List books",
            description = "Returns all books, or only those whose title contains the given text.")
    @GetMapping
    public List<BookResponse> getAllBooks(@RequestParam(required = false) String title) {
        return bookService.getAll(title);
    }

    @Operation(summary = "List books up to a price",
            description = "Returns books cheaper than or equal to the price, cheapest first. Returns 400 (ERR-1004) if price is missing.")
    @GetMapping("/cheaper-than")
    public List<BookResponse> getBooksCheaperThan(@RequestParam BigDecimal price) {
        return bookService.getCheaperThan(price);
    }

    @Operation(summary = "Link an author to a book",
            description = "Returns 404 (ERR-2500) if the book is missing, 404 (ERR-2400) if the author is missing, "
                    + "409 (ERR-2502) if they are already linked.")
    @PostMapping("/{bookId}/authors/{authorId}")
    @ResponseStatus(HttpStatus.CREATED)
    public BookResponse addAuthorToBook(@PathVariable Long bookId, @PathVariable Long authorId) {
        return bookService.addAuthor(bookId, authorId);
    }

    @Operation(summary = "Unlink an author from a book",
            description = "Returns 404 (ERR-2503) if the author is not linked to the book.")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{bookId}/authors/{authorId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeAuthorFromBook(@PathVariable Long bookId, @PathVariable Long authorId){
        bookService.removeAuthor(bookId, authorId);
    }

    @Operation(summary = "Get a book (second-level cache demo)",
            description = "Loads the book by primary key so Hibernate can serve it from the cache. Returns 404 (ERR-2500) if missing.")
    @GetMapping("{id}/cache")
    public BookResponse cacheBook(@PathVariable Long id) {
        return bookService.getByIdFromCache(id);
    }

    @Operation(summary = "Update a book",
            description = "Returns 404 (ERR-2500) if it does not exist, 409 (ERR-2501) if the title is used by another book, "
                    + "400 (ERR-1000) if the body is invalid.")
    @PutMapping("/{id}")
    public BookResponse updateBook(
            @PathVariable Long id,
            @RequestBody @Valid BookRequest request
    ) {
        return bookService.update(request, id);
    }

}