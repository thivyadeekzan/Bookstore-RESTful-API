/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.bookstore.bookstoreapi.models;

/**
 *
 * @author mthiv
 */

import java.util.ArrayList;
import java.util.List;


public class Cart {
    private Long customerId;
    private List<CartItem> items = new ArrayList<>();
    private double totalAmount;
    
    // Constructors
    public Cart() {}
    
    public Cart(Long customerId) {
        this.customerId = customerId;
    }
    
    // Getters and Setters
    public Long getCustomerId() {
        return customerId;
    }
    
    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }
    
    public List<CartItem> getItems() {
        return items;
    }
    
    public void setItems(List<CartItem> items) {
        this.items = items;
        recalculateTotal();
    }
    
    public double getTotalAmount() {
        return totalAmount;
    }
    
    // Helper methods
    public void addItem(CartItem item) {
        // Check if book already exists in cart
        for (CartItem existingItem : items) {
            if (existingItem.getBookId().equals(item.getBookId())) {
                // Update quantity instead of adding new item
                existingItem.setQuantity(existingItem.getQuantity() + item.getQuantity());
                recalculateTotal();
                return;
            }
        }
        
        // If book not already in cart, add new item
        items.add(item);
        recalculateTotal();
    }
    
    public void updateItemQuantity(Long bookId, int quantity) {
        for (CartItem item : items) {
            if (item.getBookId().equals(bookId)) {
                item.setQuantity(quantity);
                recalculateTotal();
                return;
            }
        }
    }
    
    public void removeItem(Long bookId) {
        items.removeIf(item -> item.getBookId().equals(bookId));
        recalculateTotal();
    }
    
    public void clear() {
        items.clear();
        totalAmount = 0;
    }
    
    private void recalculateTotal() {
        this.totalAmount = items.stream()
            .mapToDouble(CartItem::getSubtotal)
            .sum();
    }
}
