package com.extio.booksApi.service;

import com.extio.booksApi.entity.Author;
import com.extio.booksApi.entity.Book;
import com.extio.booksApi.repository.AuthorRepository;
import com.extio.booksApi.repository.BookRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
    public Book saveBook(Book book,Long authorId){
        Author author = authorRepository.findById(authorId)
                .orElseThrow(() -> new EntityNotFoundException("Author not found: "+ authorId));

        book.setAuthor(author);

        return bookRepository.save(book);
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

    public Page<Book> getAllBooks(Pageable pageable) {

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

        List<Book> books = bookRepository.findBooksPage(
                pageSize,
                offset,
                sortBy,
                direction
        );

        long totalBooks = bookRepository.countAllBooks();

        return new PageImpl<>(books, pageable, totalBooks);
    }
}
