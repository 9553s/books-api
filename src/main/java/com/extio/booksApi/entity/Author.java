package com.extio.booksApi.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.extio.booksApi.entity.Author;

import java.util.ArrayList;
import java.util.List;


    @Setter
    @Getter
    @Entity
    @NoArgsConstructor
    @Table(name = "authors",schema = "books_management")
    public class Author{

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(nullable = false, length = 150)
        private String name;

        @Column(nullable = false, unique = true,length = 255)
        private String email;

        @JsonManagedReference
        @OneToMany(mappedBy = "author")
        private List<Book> books = new ArrayList<>();



    }

