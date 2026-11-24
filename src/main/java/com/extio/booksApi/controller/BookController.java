package com.extio.booksApi.controller;

import com.extio.booksApi.dto.BookRequest;
import com.extio.booksApi.dto.BookResponse;
import com.extio.booksApi.entity.Book;
import com.extio.booksApi.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;


    @GetMapping
    public Page<BookResponse> getAllBooks(@ParameterObject Pageable pageable){
        return bookService.getAllBooks(pageable);
    }

    @GetMapping("/{id}")
    public Book getBookById(@PathVariable Long id){
        return bookService.findBookById(id);
    }

    @PostMapping
    public BookResponse createBook(
            @Valid @RequestBody BookRequest request
    ) {
        return bookService.saveBook(request);
    }

    @PutMapping("/{id}")
    public Book updateById(@PathVariable Long id ,@RequestBody Book book){
        return bookService.updateBook(id,book);
    }

   /* @PostMapping
    public Book createBook(@RequestBody Book book){
        return bookService.saveBook(book);


    }*/

    @DeleteMapping("/{id}")
    public void delectBookById(@PathVariable Long id) {
        bookService.deleteBook(id);

    }

    @GetMapping("/search")
    public Page<BookResponse> searchBooks(
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String genre,
            @ParameterObject Pageable pageable
    ){
        return bookService.searchBooks(author,genre, pageable);
    }


}
