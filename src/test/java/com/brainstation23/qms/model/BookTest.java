package com.brainstation23.qms.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class BookTest {

    private Validator validator;
    private Book book;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
        book = new Book();
    }

    @Test
    void testCreateBook() {
        book.setTitle("Test Book");
        book.setAuthor("Test Author");
        book.setIsbn("1234567890123");
        book.setPublishedDate(LocalDate.of(2024, 1, 1));
        book.setPages(300);

        assertEquals("Test Book", book.getTitle());
        assertEquals("Test Author", book.getAuthor());
        assertEquals("1234567890123", book.getIsbn());
        assertEquals(300, book.getPages());
    }

    @Test
    void testBookToString() {
        book.setId(1L);
        book.setTitle("Django Guide");
        book.setAuthor("John Doe");
        book.setIsbn("9876543210987");
        book.setPublishedDate(LocalDate.of(2023, 6, 15));
        book.setPages(450);

        String toString = book.toString();
        assertTrue(toString.contains("Django Guide"));
        assertTrue(toString.contains("John Doe"));
    }

    @Test
    void testBookValidation_ValidBook() {
        book.setTitle("Valid Book");
        book.setAuthor("Valid Author");
        book.setIsbn("1234567890123");
        book.setPublishedDate(LocalDate.of(2024, 1, 1));
        book.setPages(300);

        Set<ConstraintViolation<Book>> violations = validator.validate(book);
        assertTrue(violations.isEmpty());
    }

    @Test
    void testBookValidation_EmptyTitle() {
        book.setAuthor("Test Author");
        book.setIsbn("1234567890123");
        book.setPublishedDate(LocalDate.of(2024, 1, 1));
        book.setPages(300);

        Set<ConstraintViolation<Book>> violations = validator.validate(book);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("title")));
    }

    @Test
    void testBookValidation_EmptyAuthor() {
        book.setTitle("Test Book");
        book.setIsbn("1234567890123");
        book.setPublishedDate(LocalDate.of(2024, 1, 1));
        book.setPages(300);

        Set<ConstraintViolation<Book>> violations = validator.validate(book);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("author")));
    }

    @Test
    void testBookValidation_InvalidPages() {
        book.setTitle("Test Book");
        book.setAuthor("Test Author");
        book.setIsbn("1234567890123");
        book.setPublishedDate(LocalDate.of(2024, 1, 1));
        book.setPages(0);

        Set<ConstraintViolation<Book>> violations = validator.validate(book);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("pages")));
    }
}

