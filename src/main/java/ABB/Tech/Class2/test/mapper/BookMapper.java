package ABB.Tech.Class2.test.mapper;

import ABB.Tech.Class2.test.entity.AuthorBook;
import ABB.Tech.Class2.test.entity.Book;
import ABB.Tech.Class2.test.request.BookRequest;
import ABB.Tech.Class2.test.response.AuthorResponse;
import ABB.Tech.Class2.test.response.BookResponse;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface BookMapper {


    @Mapping(target = "id" , ignore = true)
    @Mapping(target = "authorBooks" , ignore = true)
    Book toEntity(BookRequest request);

    @Mapping(target = "authors" , ignore = true)
    BookResponse toResponse(Book book);

    List<BookResponse> toResponseList(List<Book> books);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "authorBooks", ignore = true)
    void updateEntity(BookRequest request, @MappingTarget Book book);

    @Named("withAuthors")
    @Mapping(target = "authors", source = "authorBooks", qualifiedByName = "authorBooksToAuthors")
    BookResponse toDetailResponse(Book book);

    @Named("authorBooksToAuthors")
    default List<AuthorResponse> authorBooksToAuthors(List<AuthorBook> authorBooks) {
        if (authorBooks == null) {
            return List.of();
        }
        return authorBooks.stream()
                .map(ab -> new AuthorResponse(
                        ab.getAuthor().getId(),
                        ab.getAuthor().getName(),
                        ab.getAuthor().getSurname(),
                        ab.getAuthor().getCountry()))
                .toList();
    }
}
