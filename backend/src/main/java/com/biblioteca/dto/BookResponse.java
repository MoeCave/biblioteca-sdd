package com.biblioteca.dto;

import com.biblioteca.model.Book;
import com.biblioteca.model.BookStatus;

public record BookResponse(
        Long id,
        String isbn,
        String title,
        String author,
        Integer publicationYear,
        BookStatus status
) {
    public static BookResponse fromEntity(Book book) {
        return new BookResponse(
                book.getId(),
                book.getIsbn(),
                book.getTitle(),
                book.getAuthor(),
                book.getPublicationYear(),
                book.getStatus()
        );
    }
}