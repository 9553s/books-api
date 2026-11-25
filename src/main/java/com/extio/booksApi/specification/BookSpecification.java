
package com.extio.booksApi.specification;

import com.extio.booksApi.entity.Book;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;

import java.util.ArrayList;
import java.util.List;

public class BookSpecification {

    // Prevent object creation because this class
    // only contains static methods.
    private BookSpecification() {
    }

    // Builds a search condition for books.
    // authorName and genre can independently be null or blank.
    public static Specification<Book> searchBooks(
            String authorName,
            String genre) {

        return (root, query, criteriaBuilder) -> {

            // Store all search conditions here.
            List<Predicate> predicates = new ArrayList<>();

            // Filter by author's name.
            // root.get("author") accesses the Book's author relationship.
            // get("name") accesses the Author's name field.
            if (authorName != null && !authorName.isBlank()) {

                predicates.add(
                        criteriaBuilder.like(
                                criteriaBuilder.lower(
                                        root.get("author").get("name")
                                ),
                                "%" + authorName.toLowerCase() + "%"
                        )
                );
            }

            // Filter by book genre.
            if (genre != null && !genre.isBlank()) {

                predicates.add(
                        criteriaBuilder.like(
                                criteriaBuilder.lower(root.get("genre")),
                                "%" + genre.toLowerCase() + "%"
                        )
                );
            }

            // Combine all conditions using AND.
            // If both filters are supplied, both must match.
            return criteriaBuilder.and(
                    predicates.toArray(new Predicate[0])
            );
        };
    }
}
