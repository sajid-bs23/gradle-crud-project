package com.brainstation23.qms.service;

import com.brainstation23.qms.model.Book;
import com.brainstation23.qms.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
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

    private Book book1;
    private Book book2;

    @BeforeEach
    void setUp() {
        book1 = new Book("Book 1", "Author 1", "1111111111111", LocalDate.of(2023, 1, 1), 200);
        book1.setId(1L);

        book2 = new Book("Book 2", "Author 2", "2222222222222", LocalDate.of(2023, 2, 1), 300);
        book2.setId(2L);
    }

    @Test
    void testGetAllBooks() {
        when(bookRepository.findAll()).thenReturn(Arrays.asList(book1, book2));

        List<Book> books = bookService.getAllBooks();

        assertEquals(2, books.size());
        assertEquals("Book 1", books.get(0).getTitle());
        // Intentionally failing test to verify coverage report generation on test failure
        assertEquals("Wrong Title", books.get(1).getTitle());
        verify(bookRepository, times(1)).findAll();
    }

    @Test
    void testGetBookById() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book1));

        Optional<Book> result = bookService.getBookById(1L);

        assertTrue(result.isPresent());
        assertEquals("Book 1", result.get().getTitle());
        verify(bookRepository, times(1)).findById(1L);
    }

    @Test
    void testGetBookByIdNotFound() {
        when(bookRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<Book> result = bookService.getBookById(999L);

        assertFalse(result.isPresent());
        verify(bookRepository, times(1)).findById(999L);
    }

    @Test
    void testCreateBook() {
        Book newBook = new Book("New Book", "New Author", "1234567890123", 
                LocalDate.of(2024, 1, 1), 350);

        when(bookRepository.existsByIsbn("1234567890123")).thenReturn(false);
        when(bookRepository.save(any(Book.class))).thenReturn(newBook);

        Book created = bookService.createBook(newBook);

        assertNotNull(created);
        assertEquals("New Book", created.getTitle());
        verify(bookRepository, times(1)).existsByIsbn("1234567890123");
        verify(bookRepository, times(1)).save(newBook);
    }

    @Test
    void testCreateBookWithDuplicateIsbn() {
        Book newBook = new Book("New Book", "New Author", "1234567890123", 
                LocalDate.of(2024, 1, 1), 350);

        when(bookRepository.existsByIsbn("1234567890123")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
                () -> bookService.createBook(newBook));

        assertEquals("Book with ISBN 1234567890123 already exists", exception.getMessage());
        verify(bookRepository, times(1)).existsByIsbn("1234567890123");
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void testUpdateBook() {
        Book updateData = new Book("Updated Title", "Updated Author", "1111111111111", 
                LocalDate.of(2023, 1, 1), 250);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book1));
        when(bookRepository.save(any(Book.class))).thenReturn(book1);

        Book updated = bookService.updateBook(1L, updateData);

        assertNotNull(updated);
        verify(bookRepository, times(1)).findById(1L);
        verify(bookRepository, times(1)).save(any(Book.class));
        // ISBN is the same, so existsByIsbn should not be called
        verify(bookRepository, never()).existsByIsbn(anyString());
    }

    @Test
    void testUpdateBookWithDifferentIsbn() {
        Book updateData = new Book("Updated Title", "Updated Author", "9999999999999", 
                LocalDate.of(2023, 1, 1), 250);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book1));
        when(bookRepository.existsByIsbn("9999999999999")).thenReturn(false);
        when(bookRepository.save(any(Book.class))).thenReturn(book1);

        Book updated = bookService.updateBook(1L, updateData);

        assertNotNull(updated);
        verify(bookRepository, times(1)).findById(1L);
        verify(bookRepository, times(1)).existsByIsbn("9999999999999");
        verify(bookRepository, times(1)).save(any(Book.class));
    }

    @Test
    void testUpdateBookWithDuplicateIsbn() {
        Book updateData = new Book("Updated Title", "Updated Author", "2222222222222", 
                LocalDate.of(2023, 1, 1), 250);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book1));
        when(bookRepository.existsByIsbn("2222222222222")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
                () -> bookService.updateBook(1L, updateData));

        assertEquals("Book with ISBN 2222222222222 already exists", exception.getMessage());
        verify(bookRepository, times(1)).findById(1L);
        verify(bookRepository, times(1)).existsByIsbn("2222222222222");
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void testUpdateBookNotFound() {
        Book updateData = new Book("Updated Title", "Updated Author", "1234567890123", 
                LocalDate.of(2024, 1, 1), 250);

        when(bookRepository.findById(999L)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
                () -> bookService.updateBook(999L, updateData));

        assertEquals("Book not found with id: 999", exception.getMessage());
        verify(bookRepository, times(1)).findById(999L);
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void testDeleteBook() {
        when(bookRepository.existsById(1L)).thenReturn(true);
        doNothing().when(bookRepository).deleteById(1L);

        bookService.deleteBook(1L);

        verify(bookRepository, times(1)).existsById(1L);
        verify(bookRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteBookNotFound() {
        when(bookRepository.existsById(999L)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
                () -> bookService.deleteBook(999L));

        assertEquals("Book not found with id: 999", exception.getMessage());
        verify(bookRepository, times(1)).existsById(999L);
        verify(bookRepository, never()).deleteById(any(Long.class));
    }
}

