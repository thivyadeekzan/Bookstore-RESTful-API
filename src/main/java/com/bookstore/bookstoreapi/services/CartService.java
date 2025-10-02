/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.bookstore.bookstoreapi.services;

/**
 *
 * @author mthiv
 */

import com.bookstore.bookstoreapi.exceptions.BookNotFoundException;
import com.bookstore.bookstoreapi.exceptions.CartNotFoundException;
import com.bookstore.bookstoreapi.exceptions.CustomerNotFoundException;
import com.bookstore.bookstoreapi.exceptions.InvalidInputException;
import com.bookstore.bookstoreapi.exceptions.OutOfStockException;
import com.bookstore.bookstoreapi.models.Book;
import com.bookstore.bookstoreapi.models.Cart;
import com.bookstore.bookstoreapi.models.CartItem;

import java.util.HashMap;
import java.util.Map;


public class CartService {
    private static final CartService instance = new CartService();
    private final Map<Long, Cart> cartsMap = new HashMap<>();
    
    // Private constructor for singleton pattern
    private CartService() {
        // Initialize carts for existing customers
        CustomerService customerService = CustomerService.getInstance();
        customerService.getAllCustomers().forEach(customer -> {
            cartsMap.put(customer.getId(), new Cart(customer.getId()));
        });
    }
    
    public static CartService getInstance() {
        return instance;
    }
    
    public Cart getCartByCustomerId(Long customerId) {
        // Check if customer exists
        CustomerService customerService = CustomerService.getInstance();
        customerService.getCustomerById(customerId); // This will throw CustomerNotFoundException if customer doesn't exist
        
        // Get or create cart for customer
        Cart cart = cartsMap.get(customerId);
        if (cart == null) {
            cart = new Cart(customerId);
            cartsMap.put(customerId, cart);
        }
        
        return cart;
    }
    
    public Cart addItemToCart(Long customerId, CartItem cartItem) {
        // Validate cart item
        if (cartItem.getBookId() == null) {
            throw new InvalidInputException("Book ID is required.");
        }
        
        if (cartItem.getQuantity() <= 0) {
            throw new InvalidInputException("Quantity must be greater than zero.");
        }
        
        // Check if book exists and get its price
        BookService bookService = BookService.getInstance();
        Book book = bookService.getBookById(cartItem.getBookId());
        
        // Check if enough stock is available
        if (book.getStock() < cartItem.getQuantity()) {
            throw new OutOfStockException("Not enough stock available for book ID " + cartItem.getBookId() + 
                    ". Available: " + book.getStock() + ", requested: " + cartItem.getQuantity());
        }
        
        // Set the correct price from the book
        cartItem.setUnitPrice(book.getPrice());
        
        // Get the customer's cart
        Cart cart = getCartByCustomerId(customerId);
        
        // Add item to cart
        cart.addItem(cartItem);
        
        return cart;
    }
    
    public Cart updateCartItemQuantity(Long customerId, Long bookId, int quantity) {
        if (quantity <= 0) {
            throw new InvalidInputException("Quantity must be greater than zero.");
        }
        
        // Check if book exists
        BookService bookService = BookService.getInstance();
        Book book = bookService.getBookById(bookId);
        
        // Check if enough stock is available
        if (book.getStock() < quantity) {
            throw new OutOfStockException("Not enough stock available for book ID " + bookId + 
                    ". Available: " + book.getStock() + ", requested: " + quantity);
        }
        
        // Get the customer's cart
        Cart cart = getCartByCustomerId(customerId);
        
        // Find the cart item
        boolean itemFound = false;
        for (CartItem item : cart.getItems()) {
            if (item.getBookId().equals(bookId)) {
                item.setQuantity(quantity);
                itemFound = true;
                break;
            }
        }
        
        if (!itemFound) {
            throw new InvalidInputException("Book ID " + bookId + " not found in the cart.");
        }
        
        return cart;
    }
    
    public Cart removeItemFromCart(Long customerId, Long bookId) {
        // Get the customer's cart
        Cart cart = getCartByCustomerId(customerId);
        
        // Find and remove the cart item
        boolean itemFound = cart.getItems().removeIf(item -> item.getBookId().equals(bookId));
        
        if (!itemFound) {
            throw new InvalidInputException("Book ID " + bookId + " not found in the cart.");
        }
        
        return cart;
    }
    
    public void clearCart(Long customerId) {
        // Get the customer's cart
        Cart cart = getCartByCustomerId(customerId);
        cart.clear();
    }
    
    // For testing and initialization
    public void clearAll() {
        cartsMap.clear();
    }
}
