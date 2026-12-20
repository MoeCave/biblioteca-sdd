package com.biblioteca.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BookRequest(
        @NotBlank(message = "ISBN is required")
        @Pattern(
                regexp = "^(?:[0-9]{9}[0-9Xx]|[0-9]{13})$",
                message = "ISBN must be a valid ISBN-10 or ISBN-13 format (without hyphens)"
        )
        String isbn,

        @NotBlank(message = "Title is required")
        @Size(max = 200, message = "Title must not exceed 200 characters")
        String title,

        @NotBlank(message = "Author is required")
        @Size(max = 150, message = "Author must not exceed 150 characters")
        String author,

        @NotNull(message = "Publication year is required")
        Integer publicationYear
) {
}