export type BookStatus = 'AVAILABLE' | 'LOANED';

export interface Book {
  id: number;
  isbn: string;
  title: string;
  author: string;
  publicationYear: number;
  status: BookStatus;
}

export interface BookRequest {
  isbn: string;
  title: string;
  author: string;
  publicationYear: number;
}