import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Book, BookRequest } from '../models/book.model';

@Injectable({
  providedIn: 'root'
})
export class BookService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8080/api/books';

  findAll(): Observable<Book[]> {
    return this.http.get<Book[]>(this.apiUrl);
  }

  create(request: BookRequest): Observable<Book> {
    return this.http.post<Book>(this.apiUrl, request);
  }

  update(id: number, request: BookRequest): Observable<Book> {
    return this.http.put<Book>(`${this.apiUrl}/${id}`, request);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  loan(id: number): Observable<Book> {
    return this.http.patch<Book>(`${this.apiUrl}/${id}/loan`, {});
  }

  returnBook(id: number): Observable<Book> {
    return this.http.patch<Book>(`${this.apiUrl}/${id}/return`, {});
  }
}