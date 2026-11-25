
package com.extio.booksApi.repository;

import com.extio.booksApi.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends
        JpaRepository<Book, Long>,
        JpaSpecificationExecutor<Book> {

    // Existing: normal book pagination
    @Query(value = """
        SELECT
            b.id AS "id",
            b.title AS "title",
            b.genre AS "genre",
            b.publication_year AS "publicationYear",
            a.name AS "authorName"
        FROM books_management.books b
            JOIN books_management.authors a
                ON a.id = b.author_id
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
    List<BookProjection> findBooksPage(
            @Param("limit") int limit,
            @Param("offset") long offset,
            @Param("sortBy") String sortBy,
            @Param("direction") String direction
    );

    // Existing: count all books
    @Query(value = """
            SELECT COUNT(*)
            FROM books_management.books
            """, nativeQuery = true)
    long countAllBooks();

    // New: search books with pagination
    @Query(value = """
        SELECT
            b.id AS "id",
            b.title AS "title",
            b.genre AS "genre",
            b.publication_year AS "publicationYear",
            a.name AS "authorName"
        FROM books_management.books b
        JOIN books_management.authors a
            ON a.id = b.author_id
            WHERE
                    (CAST(:author AS VARCHAR) IS NULL
                     OR CAST(:author AS VARCHAR) = ''
                     OR LOWER(a.name) LIKE CONCAT('%', LOWER(CAST(:author AS VARCHAR)), '%'))
                AND
                    (CAST(:genre AS VARCHAR) IS NULL
                     OR CAST(:genre AS VARCHAR) = ''
                     OR b.genre = CAST(:genre AS VARCHAR))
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
    List<BookProjection> searchBooksPage(
            @Param("author") String author,
            @Param("genre") String genre,
            @Param("limit") int limit,
            @Param("offset") long offset,
            @Param("sortBy") String sortBy,
            @Param("direction") String direction
    );

    // New: count only matching search results
    @Query(value = """
            SELECT COUNT(*)
            FROM books_management.books b
            JOIN books_management.authors a ON a.id = b.author_id
            WHERE
                (CAST(:author AS VARCHAR) IS NULL
                 OR CAST(:author AS VARCHAR) = ''
                 OR LOWER(a.name) LIKE CONCAT('%', LOWER(CAST(:author AS VARCHAR)), '%'))
            AND
                (CAST(:genre AS VARCHAR) IS NULL
                 OR CAST(:genre AS VARCHAR) = ''
                 OR b.genre = CAST(:genre AS VARCHAR))
            """, nativeQuery = true)
    long countSearchBooks(
            @Param("author") String author,
            @Param("genre") String genre
    );
}
