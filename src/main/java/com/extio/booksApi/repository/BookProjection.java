package com.extio.booksApi.repository;

public interface BookProjection {


    Long getId();
    String getTitle();
    String getGenre();
    Integer getPublicationYear();
    String getAuthorName();

}
