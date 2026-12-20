import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Book, BookRequest } from './models/book.model';
import { BookService } from './services/book.service';

@Component({
  selector: 'app-root',
  imports: [CommonModule, FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App implements OnInit {
  private readonly bookService = inject(BookService);

  books: Book[] = [];
  editingId: number | null = null;
  errorMessage = '';
  successMessage = '';
  loading = false;

  form: BookRequest = {
    isbn: '',
    title: '',
    author: '',
    publicationYear: new Date().getFullYear()
  };

  ngOnInit(): void {
    this.loadBooks();
  }

  loadBooks(): void {
    this.loading = true;
    this.bookService.findAll().subscribe({
      next: (data) => {
        this.books = data;
        this.loading = false;
      },
      error: (err) => {
        this.handleError(err, 'No se pudo cargar la lista de libros.');
        this.loading = false;
      }
    });
  }

  onSubmit(): void {
    this.clearMessages();
    if (this.editingId !== null) {
      this.bookService.update(this.editingId, this.form).subscribe({
        next: () => {
          this.successMessage = 'Libro actualizado correctamente.';
          this.resetForm();
          this.loadBooks();
        },
        error: (err) => this.handleError(err, 'Error al actualizar el libro.')
      });
    } else {
      this.bookService.create(this.form).subscribe({
        next: () => {
          this.successMessage = 'Libro creado correctamente.';
          this.resetForm();
          this.loadBooks();
        },
        error: (err) => this.handleError(err, 'Error al crear el libro.')
      });
    }
  }

  editBook(book: Book): void {
    this.clearMessages();
    this.editingId = book.id;
    this.form = {
      isbn: book.isbn,
      title: book.title,
      author: book.author,
      publicationYear: book.publicationYear
    };
  }

  cancelEdit(): void {
    this.clearMessages();
    this.resetForm();
  }

  loanBook(id: number): void {
    this.clearMessages();
    this.bookService.loan(id).subscribe({
      next: () => {
        this.successMessage = 'Libro prestado correctamente.';
        this.loadBooks();
      },
      error: (err) => this.handleError(err, 'No se pudo prestar el libro.')
    });
  }

  returnBook(id: number): void {
    this.clearMessages();
    this.bookService.returnBook(id).subscribe({
      next: () => {
        this.successMessage = 'Libro devuelto correctamente.';
        this.loadBooks();
      },
      error: (err) => this.handleError(err, 'No se pudo devolver el libro.')
    });
  }

  deleteBook(id: number): void {
    this.clearMessages();
    this.bookService.delete(id).subscribe({
      next: () => {
        this.successMessage = 'Libro eliminado correctamente.';
        if (this.editingId === id) {
          this.resetForm();
        }
        this.loadBooks();
      },
      error: (err) => this.handleError(err, 'No se pudo eliminar el libro.')
    });
  }

  private resetForm(): void {
    this.editingId = null;
    this.form = {
      isbn: '',
      title: '',
      author: '',
      publicationYear: new Date().getFullYear()
    };
  }

  private clearMessages(): void {
    this.errorMessage = '';
    this.successMessage = '';
  }

  private handleError(err: HttpErrorResponse, fallback: string): void {
    if (err.error?.details) {
      const details = Object.values(err.error.details).join(' | ');
      this.errorMessage = `${err.error.message || fallback}: ${details}`;
    } else if (err.error?.message) {
      this.errorMessage = err.error.message;
    } else {
      this.errorMessage = fallback;
    }
  }
}