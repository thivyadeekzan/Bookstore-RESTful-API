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
import java.util.Date;
import java.util.List;


public class Order {
    private Long id;
    private Long customerId;
    private Date orderDate;
    private double totalAmount;
    private String status; // e.g., "PENDING", "COMPLETED", "CANCELLED"
    private List<OrderItem> items = new ArrayList<>();
    
    // Constructors
    public Order() {
        this.orderDate = new Date(); // Set current date as default
    }
    
    public Order(Long id, Long customerId, double totalAmount, String status) {
        this.id = id;
        this.customerId = customerId;
        this.orderDate = new Date();
        this.totalAmount = totalAmount;
        this.status = status;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getCustomerId() {
        return customerId;
    }
    
    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }
    
    public Date getOrderDate() {
        return orderDate;
    }
    
    public void setOrderDate(Date orderDate) {
        this.orderDate = orderDate;
    }
    
    public double getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public List<OrderItem> getItems() {
        return items;
    }
    
    public void setItems(List<OrderItem> items) {
        this.items = items;
    }
    
    // Helper method to add item to order
    public void addItem(OrderItem item) {
        this.items.add(item);
        // Recalculate total
        this.totalAmount = this.items.stream()
            .mapToDouble(OrderItem::getSubtotal)
            .sum();
    }
}
