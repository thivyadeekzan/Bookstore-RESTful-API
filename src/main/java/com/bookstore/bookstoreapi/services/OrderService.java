/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.bookstore.bookstoreapi.services;

/**
 *
 * @author mthiv
 */

import com.bookstore.bookstoreapi.exceptions.CartNotFoundException;
import com.bookstore.bookstoreapi.exceptions.CustomerNotFoundException;
import com.bookstore.bookstoreapi.exceptions.InvalidInputException;
import com.bookstore.bookstoreapi.exceptions.OutOfStockException;
import com.bookstore.bookstoreapi.models.Book;
import com.bookstore.bookstoreapi.models.Cart;
import com.bookstore.bookstoreapi.models.CartItem;
import com.bookstore.bookstoreapi.models.Order;
import com.bookstore.bookstoreapi.models.OrderItem;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;


public class OrderService {
    private static final OrderService instance = new OrderService();
    private final Map<Long, Order> ordersMap = new HashMap<>();
    private final Map<Long, List<Order>> customerOrdersMap = new HashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);
    
    // Private constructor for singleton pattern
    private OrderService() {
        // Initialize with empty data
    }
    
    public static OrderService getInstance() {
        return instance;
    }
    
    public Order createOrderFromCart(Long customerId) {
        // Check if customer exists
        CustomerService customerService = CustomerService.getInstance();
        customerService.getCustomerById(customerId); // This will throw CustomerNotFoundException if customer doesn't exist
        
        // Get customer's cart
        CartService cartService = CartService.getInstance();
        Cart cart = cartService.getCartByCustomerId(customerId);
        
        if (cart.getItems().isEmpty()) {
            throw new InvalidInputException("Cannot create order from an empty cart.");
        }
        
        // Create a new order
        Order order = new Order();
        order.setId(idCounter.getAndIncrement());
        order.setCustomerId(customerId);
        order.setOrderDate(new Date());
        order.setStatus("PENDING");
        
        BookService bookService = BookService.getInstance();
        
        // Convert cart items to order items
        for (CartItem cartItem : cart.getItems()) {
            try {
                // Check if book exists and has enough stock
                Book book = bookService.getBookById(cartItem.getBookId());
                
                if (book.getStock() < cartItem.getQuantity()) {
                    throw new OutOfStockException("Not enough stock available for book: " + book.getTitle() + 
                            ". Available: " + book.getStock() + ", requested: " + cartItem.getQuantity());
                }
                
                // Reduce the book stock
                bookService.reduceBookStock(book.getId(), cartItem.getQuantity());
                
                // Create order item
                OrderItem orderItem = new OrderItem(
                        book.getId(), 
                        book.getTitle(), 
                        cartItem.getQuantity(), 
                        book.getPrice()
                );
                
                order.addItem(orderItem);
                
            } catch (Exception e) {
                // Rollback any stock reductions if there's an error
                // (In a real application, this would be handled with transactions)
                throw new InvalidInputException("Error processing order: " + e.getMessage());
            }
        }
        
        // Calculate total
        order.setTotalAmount(cart.getTotalAmount());
        
        // Update order status
        order.setStatus("COMPLETED");
        
        // Store the order
        ordersMap.put(order.getId(), order);
        
        // Add to customer orders map
        customerOrdersMap.computeIfAbsent(customerId, k -> new ArrayList<>()).add(order);
        
        // Clear the cart
        cartService.clearCart(customerId);
        
        return order;
    }
    
    public List<Order> getOrdersByCustomerId(Long customerId) {
        // Check if customer exists
        CustomerService customerService = CustomerService.getInstance();
        customerService.getCustomerById(customerId); // This will throw CustomerNotFoundException if customer doesn't exist
        
        return customerOrdersMap.getOrDefault(customerId, new ArrayList<>());
    }
    
    public Order getOrderById(Long customerId, Long orderId) {
        // Check if customer exists
        CustomerService customerService = CustomerService.getInstance();
        customerService.getCustomerById(customerId); // This will throw CustomerNotFoundException if customer doesn't exist
        
        List<Order> customerOrders = customerOrdersMap.getOrDefault(customerId, new ArrayList<>());
        Optional<Order> order = customerOrders.stream()
                .filter(o -> o.getId().equals(orderId))
                .findFirst();
        
        if (!order.isPresent()) {
            throw new InvalidInputException("Order with ID " + orderId + " not found for customer ID " + customerId);
        }
        
        return order.get();
    }
    
    // For testing and initialization
    public void clearAll() {
        ordersMap.clear();
        customerOrdersMap.clear();
        idCounter.set(1);
    }
}
