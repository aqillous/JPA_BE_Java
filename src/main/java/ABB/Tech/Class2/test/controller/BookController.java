package ABB.Tech.Class2.test.controller;

import ABB.Tech.Class2.test.request.BookRequest;
import ABB.Tech.Class2.test.response.AuthorResponse;
import ABB.Tech.Class2.test.response.BookResponse;
import ABB.Tech.Class2.test.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookResponse createBook(@RequestBody @Valid BookRequest request){
        return bookService.create(request);
    }

    @GetMapping("/{id}")
    public BookResponse getBookById(@PathVariable Long id) {
        return bookService.getById(id);
    }

    @GetMapping
    public List<BookResponse> getAllBooks(@RequestParam(required = false) String title) {
        return bookService.getAll(title);
    }

    @GetMapping("/cheaper-than")
    public List<BookResponse> getBooksCheaperThan(@RequestParam BigDecimal price) {
        return bookService.getCheaperThan(price);
    }

    @PostMapping("/{bookId}/authors/{authorId}")
    @ResponseStatus(HttpStatus.CREATED)
    public BookResponse addAuthorToBook(@PathVariable Long bookId, @PathVariable Long authorId) {
        return bookService.addAuthor(bookId, authorId);
    }

    @DeleteMapping("/{bookId}/authors/{authorId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeAuthorFromBook(@PathVariable Long bookId, @PathVariable Long authorId){
        bookService.removeAuthor(bookId, authorId);
    }

    @GetMapping("{id}/cache")
    public BookResponse cacheBook(@PathVariable Long id) {
        return bookService.getByIdFromCache(id);
    }

    @PutMapping("/{id}")
    public BookResponse updateBook(
            @PathVariable Long id,
            @RequestBody @Valid BookRequest request
    ) {
        return bookService.update(request, id);
    }

}
