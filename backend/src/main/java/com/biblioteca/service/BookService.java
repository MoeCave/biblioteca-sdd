package com.biblioteca.service;

import com.biblioteca.dto.BookRequest;
import com.biblioteca.dto.BookResponse;
import com.biblioteca.exception.BadRequestException;
import com.biblioteca.exception.ConflictException;
import com.biblioteca.exception.ResourceNotFoundException;
import com.biblioteca.model.Book;
import com.biblioteca.model.BookStatus;
import com.biblioteca.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Transactional(readOnly = true)
    public List<BookResponse> findAll() {
        return bookRepository.findAll().stream()
                .map(BookResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public BookResponse findById(Long id) {
        return BookResponse.fromEntity(getBookOrThrow(id));
    }

    @Transactional
    public BookResponse create(BookRequest request) {
        validatePublicationYear(request.publicationYear());
        String normalizedIsbn = request.isbn().trim().toUpperCase();

        if (bookRepository.existsByIsbn(normalizedIsbn)) {
            throw new ConflictException("A book with ISBN '" + normalizedIsbn + "' already exists");
        }

        Book book = new Book(
                normalizedIsbn,
                request.title().trim(),
                request.author().trim(),
                request.publicationYear(),
                BookStatus.AVAILABLE
        );
        return BookResponse.fromEntity(bookRepository.save(book));
    }

    @Transactional
    public BookResponse update(Long id, BookRequest request) {
        Book book = getBookOrThrow(id);
        validatePublicationYear(request.publicationYear());
        String normalizedIsbn = request.isbn().trim().toUpperCase();

        if (bookRepository.existsByIsbnAndIdNot(normalizedIsbn, id)) {
            throw new ConflictException("Another book with ISBN '" + normalizedIsbn + "' already exists");
        }

        book.setIsbn(normalizedIsbn);
        book.setTitle(request.title().trim());
        book.setAuthor(request.author().trim());
        book.setPublicationYear(request.publicationYear());

        return BookResponse.fromEntity(bookRepository.save(book));
    }

    @Transactional
    public void delete(Long id) {
        Book book = getBookOrThrow(id);
        if (book.getStatus() == BookStatus.LOANED) {
            throw new ConflictException("Cannot delete a book that is currently loaned");
        }
        bookRepository.delete(book);
    }

    @Transactional
    public BookResponse loan(Long id) {
        Book book = getBookOrThrow(id);
        if (book.getStatus() == BookStatus.LOANED) {
            throw new ConflictException("Book is already loaned");
        }
        book.setStatus(BookStatus.LOANED);
        return BookResponse.fromEntity(bookRepository.save(book));
    }

    @Transactional
    public BookResponse returnBook(Long id) {
        Book book = getBookOrThrow(id);
        if (book.getStatus() == BookStatus.AVAILABLE) {
            throw new ConflictException("Book is already available");
        }
        book.setStatus(BookStatus.AVAILABLE);
        return BookResponse.fromEntity(bookRepository.save(book));
    }

    private Book getBookOrThrow(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
    }

    private void validatePublicationYear(Integer publicationYear) {
        int currentYear = LocalDate.now().getYear();
        if (publicationYear == null || publicationYear > currentYear) {
            throw new BadRequestException("Publication year cannot be greater than " + currentYear);
        }
    }
}