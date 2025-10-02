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
import com.bookstore.bookstoreapi.exceptions.InvalidInputException;
import com.bookstore.bookstoreapi.models.Author;
import com.bookstore.bookstoreapi.models.Book;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;


public class AuthorService {
    private static final AuthorService instance = new AuthorService();
    private final Map<Long, Author> authorsMap = new HashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);
    
    // Private constructor for singleton pattern
    private AuthorService() {
        // Initialize with some sample data
        Author author1 = new Author(idCounter.getAndIncrement(), "J.K. Rowling", "British author best known for the Harry Potter series");
        Author author2 = new Author(idCounter.getAndIncrement(), "George Orwell", "English novelist and essayist");
        Author author3 = new Author(idCounter.getAndIncrement(), "Jane Austen", "English novelist known for works like Pride and Prejudice");
        
        authorsMap.put(author1.getId(), author1);
        authorsMap.put(author2.getId(), author2);
        authorsMap.put(author3.getId(), author3);
    }
    
    public static AuthorService getInstance() {
        return instance;
    }
    
    public List<Author> getAllAuthors() {
        return new ArrayList<>(authorsMap.values());
    }
    
    public Author getAuthorById(Long id) {
        Author author = authorsMap.get(id);
        if (author == null) {
            throw new AuthorNotFoundException("Author with ID " + id + " does not exist.");
        }
        return author;
    }
    
    public Author createAuthor(Author author) {
        validateAuthor(author);
        
        // Set a new ID for the author
        author.setId(idCounter.getAndIncrement());
        authorsMap.put(author.getId(), author);
        return author;
    }
    
    public Author updateAuthor(Long id, Author updatedAuthor) {
        if (!authorsMap.containsKey(id)) {
            throw new AuthorNotFoundException("Author with ID " + id + " does not exist.");
        }
        
        validateAuthor(updatedAuthor);
        
        updatedAuthor.setId(id);
        authorsMap.put(id, updatedAuthor);
        return updatedAuthor;
    }
    
    public void deleteAuthor(Long id) {
        if (!authorsMap.containsKey(id)) {
            throw new AuthorNotFoundException("Author with ID " + id + " does not exist.");
        }
        
        // Check if there are books by this author
        BookService bookService = BookService.getInstance();
        List<Book> authorBooks = bookService.getBooksByAuthorId(id);
        
        if (!authorBooks.isEmpty()) {
            throw new InvalidInputException("Cannot delete author with existing books. Delete the books first.");
        }
        
        authorsMap.remove(id);
    }
    
    public List<Author> searchAuthors(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllAuthors();
        }
        
        String searchTerm = keyword.toLowerCase();
        return authorsMap.values().stream()
                .filter(author -> 
                    author.getName().toLowerCase().contains(searchTerm) || 
                    (author.getBio() != null && author.getBio().toLowerCase().contains(searchTerm)))
                .collect(Collectors.toList());
    }
    
    private void validateAuthor(Author author) {
        if (author.getName() == null || author.getName().trim().isEmpty()) {
            throw new InvalidInputException("Author name cannot be empty.");
        }
    }
    
    // For testing and initialization
    public void clearAll() {
        authorsMap.clear();
        idCounter.set(1);
    }
}
