package com.brainstation23.qms.controller;

import com.brainstation23.qms.model.Book;
import com.brainstation23.qms.service.BookService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookService bookService;

    @Autowired
    private ObjectMapper objectMapper;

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
    void testGetEmptyBookList() throws Exception {
        when(bookService.getAllBooks()).thenReturn(Arrays.asList());

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.books").isArray())
                .andExpect(jsonPath("$.books").isEmpty());
    }

    @Test
    void testGetBookListWithBooks() throws Exception {
        when(bookService.getAllBooks()).thenReturn(Arrays.asList(book1, book2));

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.books").isArray())
                .andExpect(jsonPath("$.books.length()").value(2))
                .andExpect(jsonPath("$.books[0].title").value("Book 1"))
                .andExpect(jsonPath("$.books[1].title").value("Book 2"));
    }

    @Test
    void testCreateBookSuccess() throws Exception {
        Book newBook = new Book("New Book", "New Author", "1234567890123", LocalDate.of(2024, 1, 1), 350);
        newBook.setId(3L);

        when(bookService.createBook(any(Book.class))).thenReturn(newBook);

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newBook)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("New Book"))
                .andExpect(jsonPath("$.author").value("New Author"))
                .andExpect(jsonPath("$.isbn").value("1234567890123"));
    }

    @Test
    void testCreateBookMissingField() throws Exception {
        Book incompleteBook = new Book();
        incompleteBook.setTitle("Incomplete Book");
        incompleteBook.setAuthor("Some Author");

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(incompleteBook)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testGetBookDetail() throws Exception {
        when(bookService.getBookById(1L)).thenReturn(Optional.of(book1));

        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Book 1"))
                .andExpect(jsonPath("$.author").value("Author 1"));
    }

    @Test
    void testGetBookNotFound() throws Exception {
        when(bookService.getBookById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/books/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Book not found"));
    }

    @Test
    void testUpdateBookSuccess() throws Exception {
        Book updatedBook = new Book("Updated Title", "Updated Author", "1111111111111", 
                LocalDate.of(2023, 1, 1), 250);
        updatedBook.setId(1L);

        when(bookService.updateBook(eq(1L), any(Book.class))).thenReturn(updatedBook);

        mockMvc.perform(put("/api/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedBook)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Title"))
                .andExpect(jsonPath("$.author").value("Updated Author"))
                .andExpect(jsonPath("$.pages").value(250));
    }

    @Test
    void testUpdateBookNotFound() throws Exception {
        Book updateData = new Book("New Title", "New Author", "1234567890123", 
                LocalDate.of(2024, 1, 1), 200);

        when(bookService.updateBook(eq(999L), any(Book.class)))
                .thenThrow(new IllegalArgumentException("Book not found with id: 999"));

        mockMvc.perform(put("/api/books/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateData)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Book not found with id: 999"));
    }

    @Test
    void testDeleteBookSuccess() throws Exception {
        doNothing().when(bookService).deleteBook(1L);

        mockMvc.perform(delete("/api/books/1"))
                .andExpect(status().isNoContent())
                .andExpect(jsonPath("$.message").value("Book deleted successfully"));

        verify(bookService, times(1)).deleteBook(1L);
    }

    @Test
    void testDeleteBookNotFound() throws Exception {
        doThrow(new IllegalArgumentException("Book not found with id: 999"))
                .when(bookService).deleteBook(999L);

        mockMvc.perform(delete("/api/books/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Book not found with id: 999"));
    }
}

