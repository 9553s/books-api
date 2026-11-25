package com.extio.booksApi.dto;

public record AuthorResponse(
        Long id,
        String name,
        String email
) {
}