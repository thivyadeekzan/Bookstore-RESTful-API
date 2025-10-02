/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.bookstore.bookstoreapi.services;

/**
 *
 * @author mthiv
 */

import com.bookstore.bookstoreapi.exceptions.AuthorNotFoundException;
import com.bookstore.bookstoreapi.exceptions.BookNotFoundException;
import com.bookstore.bookstoreapi.exceptions.InvalidInputException;
import com.bookstore.bookstoreapi.exceptions.OutOfStockException;
import com.bookstore.bookstoreapi.models.Book;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;


public class BookService {
    private static final BookService instance = new BookService();
    private final Map<Long, Book> booksMap = new HashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);
    
    // Private constructor for singleton pattern
    private BookService() {
        // Initialize with some sample data
        Book book1 = new Book(idCounter.getAndIncrement(), "Harry Potter and the Philosopher's Stone", 1L, 
                "978-0-7475-3269-9", 1997, 15.99, 50);
        Book book2 = new Book(idCounter.getAndIncrement(), "1984", 2L, 
                "978-0-451-52493-5", 1949, 12.99, 30);
        Book book3 = new Book(idCounter.getAndIncrement(), "Pride and Prejudice", 3L, 
                "978-0-19-953556-9", 1813, 9.99, 20);
        
        booksMap.put(book1.getId(), book1);
        booksMap.put(book2.getId(), book2);
        booksMap.put(book3.getId(), book3);
    }
    
    public static BookService getInstance() {
        return instance;
    }
    
    public List<Book> getAllBooks() {
        return new ArrayList<>(booksMap.values());
    }
    
    public Book getBookById(Long id) {
        Book book = booksMap.get(id);
        if (book == null) {
            throw new BookNotFoundException("Book with ID " + id + " does not exist.");
        }
        return book;
    }
    
    public Book createBook(Book book) {
        validateBook(book);
        
        // Check if author exists
        AuthorService authorService = AuthorService.getInstance();
        try {
            authorService.getAuthorById(book.getAuthorId());
        } catch (AuthorNotFoundException e) {
            throw new AuthorNotFoundException("Author with ID " + book.getAuthorId() + " does not exist.");
        }
        
        // Set a new ID for the book
        book.setId(idCounter.getAndIncrement());
        booksMap.put(book.getId(), book);
        return book;
    }
    
    public Book updateBook(Long id, Book updatedBook) {
        if (!booksMap.containsKey(id)) {
            throw new BookNotFoundException("Book with ID " + id + " does not exist.");
        }
        
        validateBook(updatedBook);
        
        // Check if author exists
        AuthorService authorService = AuthorService.getInstance();
        try {
            authorService.getAuthorById(updatedBook.getAuthorId());
        } catch (AuthorNotFoundException e) {
            throw new AuthorNotFoundException("Author with ID " + updatedBook.getAuthorId() + " does not exist.");
        }
        
        updatedBook.setId(id);
        booksMap.put(id, updatedBook);
        return updatedBook;
    }
    
    public void deleteBook(Long id) {
        if (!booksMap.containsKey(id)) {
            throw new BookNotFoundException("Book with ID " + id + " does not exist.");
        }
        
        booksMap.remove(id);
    }
    
    public List<Book> getBooksByAuthorId(Long authorId) {
        return booksMap.values().stream()
                .filter(book -> book.getAuthorId().equals(authorId))
                .collect(Collectors.toList());
    }
    
    public void reduceBookStock(Long bookId, int quantity) {
        Book book = getBookById(bookId);
        
        if (book.getStock() < quantity) {
            throw new OutOfStockException("Not enough stock for book with ID " + bookId + 
                    ". Available: " + book.getStock() + ", requested: " + quantity);
        }
        
        book.setStock(book.getStock() - quantity);
    }
    
    private void validateBook(Book book) {
        List<String> errors = new ArrayList<>();
        
        if (book.getTitle() == null || book.getTitle().trim().isEmpty()) {
            errors.add("Book title cannot be empty.");
        }
        
        if (book.getIsbn() == null || book.getIsbn().trim().isEmpty()) {
            errors.add("ISBN cannot be empty.");
        }
        
        // Check if publication year is not in the future
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        if (book.getPublicationYear() > currentYear) {
            errors.add("Publication year cannot be in the future.");
        }
        
        if (book.getPrice() < 0) {
            errors.add("Price cannot be negative.");
        }
        
        if (book.getStock() < 0) {
            errors.add("Stock cannot be negative.");
        }
        
        if (!errors.isEmpty()) {
            throw new InvalidInputException(String.join(" ", errors));
        }
    }
    
    // For testing and initialization
    public void clearAll() {
        booksMap.clear();
        idCounter.set(1);
    }
}
