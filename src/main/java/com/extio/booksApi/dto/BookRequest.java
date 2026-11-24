package com.extio.booksApi.dto;

import jakarta.validation.constraints.*;

public record BookRequest(

        @NotBlank(message = "booktitke is required")
        @Size(max = 255,message ="Title cannot exceed 255char")
        String title,

        @Size(max = 100, message = "Genre cannot exceed 100 characters")
        String genre,


        @Min(value = 1000, message = "Publication year must be at least 1000")
        Integer publicationYear,

        @NotNull(message = "Author ID is required")
        @Positive(message = "Author ID must be positive")
        Long authorId

) {
}
