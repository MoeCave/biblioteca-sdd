package com.biblioteca.service;

import com.biblioteca.dto.BookRequest;
import com.biblioteca.dto.BookResponse;
import com.biblioteca.exception.BadRequestException;
import com.biblioteca.exception.ConflictException;
import com.biblioteca.exception.ResourceNotFoundException;
import com.biblioteca.model.Book;
import com.biblioteca.model.BookStatus;
import com.biblioteca.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    void create_validBook_returnsAvailableBook() {
        BookRequest request = new BookRequest("9780132350884", "Clean Code", "Robert C. Martin", 2008);
        when(bookRepository.existsByIsbn("9780132350884")).thenReturn(false);
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> {
            Book b = inv.getArgument(0);
            b.setId(1L);
            return b;
        });

        BookResponse response = bookService.create(request);

        assertEquals(1L, response.id());
        assertEquals(BookStatus.AVAILABLE, response.status());
        assertEquals("9780132350884", response.isbn());
    }

    @Test
    void create_duplicateIsbn_throwsConflict() {
        BookRequest request = new BookRequest("9780132350884", "Clean Code", "Robert C. Martin", 2008);
        when(bookRepository.existsByIsbn("9780132350884")).thenReturn(true);

        assertThrows(ConflictException.class, () -> bookService.create(request));
        verify(bookRepository, never()).save(any());
    }

    @Test
    void create_futureYear_throwsBadRequest() {
        int futureYear = LocalDate.now().getYear() + 1;
        BookRequest request = new BookRequest("9780132350884", "Future Book", "Author", futureYear);

        assertThrows(BadRequestException.class, () -> bookService.create(request));
        verify(bookRepository, never()).save(any());
    }

    @Test
    void loan_availableBook_changesStatusToLoaned() {
        Book book = new Book("9780132350884", "Clean Code", "Robert C. Martin", 2008, BookStatus.AVAILABLE);
        book.setId(1L);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

        BookResponse response = bookService.loan(1L);

        assertEquals(BookStatus.LOANED, response.status());
    }

    @Test
    void loan_alreadyLoanedBook_throwsConflict() {
        Book book = new Book("9780132350884", "Clean Code", "Robert C. Martin", 2008, BookStatus.LOANED);
        book.setId(1L);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        assertThrows(ConflictException.class, () -> bookService.loan(1L));
        verify(bookRepository, never()).save(any());
    }

    @Test
    void returnBook_availableBook_throwsConflict() {
        Book book = new Book("9780132350884", "Clean Code", "Robert C. Martin", 2008, BookStatus.AVAILABLE);
        book.setId(1L);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        assertThrows(ConflictException.class, () -> bookService.returnBook(1L));
        verify(bookRepository, never()).save(any());
    }

    @Test
    void delete_loanedBook_throwsConflict() {
        Book book = new Book("9780132350884", "Clean Code", "Robert C. Martin", 2008, BookStatus.LOANED);
        book.setId(1L);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        assertThrows(ConflictException.class, () -> bookService.delete(1L));
        verify(bookRepository, never()).delete(any());
    }

    @Test
    void findById_missingBook_throwsNotFound() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> bookService.findById(99L));
    }
}