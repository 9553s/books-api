package com.extio.booksApi.specification;

import com.extio.booksApi.entity.Book;
import org.springframework.data.jpa.domain.Specification;

public class BookSpecification {

    public static Specification<Book> hasGenre(String genre){
        return (root, query, criteriaBuilder) ->{
            return criteriaBuilder.equal(
                    root.get("genre"),
                    genre
            );
        };
    }

    public static Specification<Book> hasAuthor(String author){
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("author").get("name")),
                        "%" + author.toLowerCase() + "%");

    }
}
