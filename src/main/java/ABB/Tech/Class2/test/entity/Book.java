package ABB.Tech.Class2.test.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.Cache;


import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "books")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Check(name = "chk_book_price" , constraints = "price >= 0")
@Cacheable
@Cache(
        usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE,
        region = "books"
)
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false ,  length = 150)
    private String title;

    @Column(name = "price", nullable = false, precision = 8 , scale = 2)
    private BigDecimal price;

    @Column(name = "page_count", nullable = false)
    private Integer pageCount;

    @OneToMany(
            mappedBy = "book",
            fetch = FetchType.LAZY,
            orphanRemoval = true,
            cascade = CascadeType.ALL
    )
    @Cache(
            usage = CacheConcurrencyStrategy.READ_WRITE,
            region = "book-authorBooks"
    )
    private List<AuthorBook> authorBooks = new ArrayList<>();
}
