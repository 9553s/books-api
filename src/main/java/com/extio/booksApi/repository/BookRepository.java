package com.extio.booksApi.repository;

import com.extio.booksApi.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Long>, JpaSpecificationExecutor<Book> {

    @Query(value = """
            SELECT b.*
            FROM books_management.books b
            ORDER BY
              CASE WHEN :sortBy = 'title' AND :direction = 'asc'
                   THEN b.title END ASC,
              CASE WHEN :sortBy = 'title' AND :direction = 'desc'
                   THEN b.title END DESC,
              CASE WHEN :sortBy = 'publicationYear' AND :direction = 'asc'
                   THEN b.publication_year END ASC,
              CASE WHEN :sortBy = 'publicationYear' AND :direction = 'desc'
                   THEN b.publication_year END DESC,
              CASE WHEN :sortBy = 'genre' AND :direction = 'asc'
                   THEN b.genre END ASC,
              CASE WHEN :sortBy = 'genre' AND :direction = 'desc'
                   THEN b.genre END DESC,
              CASE WHEN :sortBy = 'id' AND :direction = 'asc'
                   THEN b.id END ASC,
              CASE WHEN :sortBy = 'id' AND :direction = 'desc'
                   THEN b.id END DESC,
              b.id ASC
            LIMIT :limit OFFSET :offset
            """, nativeQuery = true)
    List<Book> findBooksPage(
            @Param("limit") int limit,
            @Param("offset") long offset,
            @Param("sortBy") String sortBy,
            @Param("direction") String direction
    );

    @Query(value = """
            SELECT COUNT(*)
            FROM books_management.books
            """, nativeQuery = true)
    long countAllBooks();
}