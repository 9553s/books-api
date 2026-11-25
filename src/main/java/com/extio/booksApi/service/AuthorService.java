package com.extio.booksApi.service;

import com.extio.booksApi.dto.AuthorRequest;
import com.extio.booksApi.dto.AuthorResponse;
import com.extio.booksApi.dto.BookResponse;
import com.extio.booksApi.entity.Author;
import com.extio.booksApi.entity.Book;
import com.extio.booksApi.repository.AuthorRepository;
import com.extio.booksApi.repository.BookRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthorService {

    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;


    @Transactional
    public AuthorResponse saveAuthor(AuthorRequest authorRequest){

        Author author = new Author();
        author.setName(authorRequest.name());
        author.setEmail(authorRequest.email());

        Author savedAuthor = authorRepository.save(author);

        return convertToResponse(savedAuthor);

    }

    @Transactional
    public Author saveAuthorWithBooks(Author author,List<Book> books){

        Author saveAuthor = authorRepository.save(author);

        for(Book book : books){
            book.setAuthor(saveAuthor);
            saveAuthor.getBooks().add(book);
            bookRepository.save(book);
        }
        return saveAuthor;
    }

    public AuthorResponse findAuthorById(Long id) {

        return authorRepository.findById(id).map(this::convertToResponse)
                .orElseThrow(() ->
                        new EntityNotFoundException("Author not found: " + id))
                ;
    }

    // find all authors
    public List<AuthorResponse> findAllAuthor(){
        return authorRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    private AuthorResponse convertToResponse(Author author) {
        return new AuthorResponse(
                author.getId(),
                author.getName(),
                author.getEmail()

        );
    }

}
