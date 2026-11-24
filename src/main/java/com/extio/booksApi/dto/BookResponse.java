
package com.extio.booksApi.dto;


public record BookResponse(
        Long id,
        String title,
        String genre,
        Integer publicationYear,
        String authorName
) {
}
