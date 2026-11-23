package com.extio.booksApi.controller;


import com.extio.booksApi.entity.Author;
import com.extio.booksApi.entity.Book;
import com.extio.booksApi.service.AuthorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/authors")
@RequiredArgsConstructor
public class AuthorController{

    private final AuthorService authorService;

    @PostMapping
    public Author createAuthor(@RequestBody Author author){
        return authorService.saveAuthor(author);
    }

    @GetMapping("/{id}")
    public Author findAuthorById(@PathVariable Long id){
        return authorService.findAuthorById(id);
    }

    @GetMapping
    public List<Author> findAllAuthors(){
        return authorService.findAllAuthor();
    }

    /*@PostMapping("//with-books")
    public  Author createAuthorWithBooks(Author author , List<Book> book){
        return authorService.saveAuthorWithBooks(author, book);
    }*/



}
