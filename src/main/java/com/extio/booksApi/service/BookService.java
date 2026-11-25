package com.extio.booksApi.service;

import com.extio.booksApi.dto.BookRequest;
import com.extio.booksApi.dto.BookResponse;
import com.extio.booksApi.entity.Author;
import com.extio.booksApi.entity.Book;
import com.extio.booksApi.repository.AuthorRepository;
import com.extio.booksApi.repository.BookProjection;
import com.extio.booksApi.repository.BookRepository;
import com.extio.booksApi.specification.BookSpecification;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;


@Service
@RequiredArgsConstructor
@Transactional(readOnly =true)
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    /*@Transactional
    public Book saveBook(Book book){

        return bookRepository.save(book);
    }*/

    @Transactional
    public BookResponse saveBook(BookRequest request) {

        Author author = authorRepository.findById(request.authorId())
                .orElseThrow(() ->
                        new RuntimeException("Author not found")
                );

        Book book = new Book();

        book.setTitle(request.title());
        book.setGenre(request.genre());
        book.setPublicationYear(request.publicationYear());
        book.setAuthor(author);

        Book savedBook = bookRepository.save(book);

        return convertToResponse(savedBook);
    }

    public Book findBookById(Long id){
        return bookRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("book not found with id:"+ id));
    }

    @Transactional
    public Book updateBook(Long id, Book request){

        Book existingBook = bookRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("BOOK not found with id: "+id));


        existingBook.setTitle(request.getTitle());
        existingBook.setGenre(request.getGenre());
        existingBook.setPublicationYear(request.getPublicationYear());

        return bookRepository.save(existingBook);

    }

    // Build a JPA Specification using the optional search filters.
    private Specification<Book> buildBookSpecification(
            String author,
            String genre) {

        // BookSpecification handles both filters.
        return BookSpecification.searchBooks(author, genre);
    }



    @Transactional
    public void deleteBook(Long id){
        if(!bookRepository.existsById(id)) {
            throw new EntityNotFoundException("book not found with id : "+id);

        }
        bookRepository.deleteById(id);
    }

    @Transactional
    public Book changeBookAuthor(Long bookId, Long authorId) {

        Book book =  bookRepository.findById(bookId)
                .orElseThrow(() -> new EntityNotFoundException("book not found" ));

        Author author= authorRepository.findById(authorId)
                .orElseThrow(() -> new EntityNotFoundException("Author not found") );

        book.setAuthor(author);

        return bookRepository.save(book);

    }

    public Page<BookResponse> getAllBooks(Pageable pageable) {

        int pageSize = pageable.getPageSize();
        long offset = pageable.getOffset();

        Sort.Order order = pageable.getSort()
                .stream()
                .findFirst()
                .orElse(Sort.Order.asc("title"));

        Set<String> allowedFields = Set.of(
                "title",
                "publicationYear",
                "genre",
                "id"
        );

        String sortBy = order.getProperty();

        if (!allowedFields.contains(sortBy)) {
            throw new IllegalArgumentException("Invalid sort field: " + sortBy);
        }

        String direction = order.getDirection().name().toLowerCase();

        List<BookProjection> books = bookRepository.findBooksPage(
                pageSize,
                offset,
                sortBy,
                direction
        );

        long totalBooks = bookRepository.countAllBooks();

        Page<BookProjection> bookPage = new PageImpl<>(
                books,
                pageable,
                totalBooks
        );

        return bookPage.map(this::convertToResponse);
    }

    // search books using JPA Specifications
    /*public Page<Book> searchBooks(
            String author, String genre, Pageable pageable
    ) {
        Specification<Book> specification =
                (root,query,critieriBuilder) ->critieriBuilder.conjunction();
        if(author != null && !author.isBlank()){
            specification = specification.and(
                    BookSpecification.hasAuthor(author)
            );
        }
        if(genre != null && !genre.isBlank()){
            specification = specification.and(
                    BookSpecification.hasGenre(genre)
            );
        }

        return bookRepository.findAll(specification, pageable);
    }*/

    public Page<BookResponse> searchBooks(
            String author,
            String genre,
            Pageable pageable
    ) {
        author = (author == null || author.isBlank()) ? null : author.trim();
        genre = (genre == null || genre.isBlank()) ? null : genre.trim();

        String sortBy = "title";
        String direction = "asc";

        if (pageable.getSort().isSorted()) {
            Sort.Order order = pageable.getSort().iterator().next();

            Set<String> allowedFields = Set.of(
                    "title", "publicationYear", "genre", "id"
            );

            if (allowedFields.contains(order.getProperty())) {
                sortBy = order.getProperty();
                direction = order.getDirection().name().toLowerCase();
            }
        }

        List<BookProjection> books = bookRepository.searchBooksPage(
                author,
                genre,
                pageable.getPageSize(),
                pageable.getOffset(),
                sortBy,
                direction
        );

        long totalBooks = bookRepository.countSearchBooks(author, genre);

        Page<BookProjection> bookPage = new PageImpl<>(
                books,
                pageable,
                totalBooks
        );

        return bookPage.map(this::convertToResponse);
    }
    private BookResponse convertToResponse(BookProjection book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getGenre(),
                book.getPublicationYear(),
                book.getAuthorName()
        );
    }

    private BookResponse convertToResponse(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getGenre(),
                book.getPublicationYear(),
                book.getAuthor().getName()
        );
    }

}
