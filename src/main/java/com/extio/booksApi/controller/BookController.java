package com.extio.booksApi.controller;

import com.extio.booksApi.entity.Book;
import com.extio.booksApi.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;


    @GetMapping
    public Page<Book> getAllBooks(Pageable pageable){
        return bookService.getAllBooks(pageable);
    }

    @GetMapping("/{id}")
    public Book getBookById(@PathVariable Long id){
        return bookService.findBookById(id);
    }

    @PostMapping("/with-authorId")
    public Book createBook(@RequestBody Book book,
                           @RequestParam Long authorId) {
        return bookService.saveBook(book, authorId);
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


}
