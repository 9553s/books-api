package com.extio.booksApi.repository;


import com.extio.booksApi.entity.Author;
import com.extio.booksApi.entity.Book;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
public class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private AuthorRepository authorRepository;

    @Container
    @ServiceConnection
    static final PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:9.6.24")
                    .withDatabaseName("books_test")
                    .withUsername("test")
                    .withPassword("test");

    @Test
    void shouldSaveAndfindBook() {


        //Arrang: create author
        Author author = new Author();
        author.setName("Test Author");
        author.setEmail("testauthor@email.com");

        Author saveAuthor = authorRepository.save(author);

        //arrang: create book
        Book book = new Book();
        book.setTitle("Test Driven");
        book.setGenre("Programming");
        book.setPublicationYear(2024);
        book.setAuthor(saveAuthor);

        //act save book
        Book savedBook = bookRepository.save(book);

        //act: retrieve book
        Book foundBook = bookRepository.findById(savedBook.getId())
                .orElseThrow();

        //Assert
        assertNotNull(foundBook.getId());
        assertEquals("Test Driven", foundBook.getTitle());
        assertEquals("Programming", foundBook.getGenre());
        assertEquals("Test Author", foundBook.getAuthor().getName());


    }

    @Test
    void shouldRetrieveBookWithItsAuthor() {

        // Arrange
        Author author = new Author();
        author.setName("Martin Fowler");
        author.setEmail("martin@example.com");

        Author savedAuthor = authorRepository.save(author);

        Book book = new Book();
        book.setTitle("Refactoring");
        book.setGenre("Programming");
        book.setPublicationYear(2018);
        book.setAuthor(savedAuthor);

        Book savedBook = bookRepository.save(book);

        // Act
        Book foundBook = bookRepository.findById(savedBook.getId())
                .orElseThrow();

        // Assert
        assertNotNull(foundBook);
        assertEquals("Refactoring", foundBook.getTitle());
        assertEquals("Martin Fowler", foundBook.getAuthor().getName());
    }


}
