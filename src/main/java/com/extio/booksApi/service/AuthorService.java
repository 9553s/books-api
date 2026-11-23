package com.extio.booksApi.service;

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
    public Author saveAuthor(Author author){

        return authorRepository.save(author);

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

    public Author findAuthorById(Long id){


        return authorRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Author not found:"+ id));
    }

    // find all authors
    public List<Author> findAllAuthor(){
        return  authorRepository.findAll();
    }

}
