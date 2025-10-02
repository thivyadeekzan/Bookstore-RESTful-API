/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.bookstore.bookstoreapi.services;

/**
 *
 * @author mthiv
 */

import com.bookstore.bookstoreapi.exceptions.CustomerNotFoundException;
import com.bookstore.bookstoreapi.exceptions.InvalidInputException;
import com.bookstore.bookstoreapi.models.Customer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;


public class CustomerService {
    private static final CustomerService instance = new CustomerService();
    private final Map<Long, Customer> customersMap = new HashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);
    
    // Regular expression for validating email format
    private static final Pattern EMAIL_PATTERN = 
            Pattern.compile("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,6}$", Pattern.CASE_INSENSITIVE);
    
    // Private constructor for singleton pattern
    private CustomerService() {
        // Initialize with some sample data
        Customer customer1 = new Customer(
                idCounter.getAndIncrement(), "John Doe", "john.doe@example.com", "password123");
        Customer customer2 = new Customer(
                idCounter.getAndIncrement(), "Jane Smith", "jane.smith@example.com", "password456");
        
        customersMap.put(customer1.getId(), customer1);
        customersMap.put(customer2.getId(), customer2);
    }
    
    public static CustomerService getInstance() {
        return instance;
    }
    
    public List<Customer> getAllCustomers() {
        return new ArrayList<>(customersMap.values());
    }
    
    public Customer getCustomerById(Long id) {
        Customer customer = customersMap.get(id);
        if (customer == null) {
            throw new CustomerNotFoundException("Customer with ID " + id + " does not exist.");
        }
        return customer;
    }
    
    public Customer createCustomer(Customer customer) {
        validateCustomer(customer);
        
        // Check if email is already in use
        boolean emailExists = customersMap.values().stream()
                .anyMatch(c -> c.getEmail().equalsIgnoreCase(customer.getEmail()));
        
        if (emailExists) {
            throw new InvalidInputException("Email address is already in use.");
        }
        
        // Set a new ID for the customer
        customer.setId(idCounter.getAndIncrement());
        customersMap.put(customer.getId(), customer);
        return customer;
    }
    
    public Customer updateCustomer(Long id, Customer updatedCustomer) {
        if (!customersMap.containsKey(id)) {
            throw new CustomerNotFoundException("Customer with ID " + id + " does not exist.");
        }
        
        validateCustomer(updatedCustomer);
        
        // Check if email is already in use by another customer
        boolean emailExists = customersMap.values().stream()
                .anyMatch(c -> !c.getId().equals(id) && c.getEmail().equalsIgnoreCase(updatedCustomer.getEmail()));
        
        if (emailExists) {
            throw new InvalidInputException("Email address is already in use by another customer.");
        }
        
        updatedCustomer.setId(id);
        customersMap.put(id, updatedCustomer);
        return updatedCustomer;
    }
    
    public void deleteCustomer(Long id) {
        if (!customersMap.containsKey(id)) {
            throw new CustomerNotFoundException("Customer with ID " + id + " does not exist.");
        }
        
        // Should also delete customer's cart and orders, but we'll keep it simple for now
        customersMap.remove(id);
    }
    
    private void validateCustomer(Customer customer) {
        List<String> errors = new ArrayList<>();
        
        if (customer.getName() == null || customer.getName().trim().isEmpty()) {
            errors.add("Customer name cannot be empty.");
        }
        
        if (customer.getEmail() == null || customer.getEmail().trim().isEmpty()) {
            errors.add("Email cannot be empty.");
        } else if (!EMAIL_PATTERN.matcher(customer.getEmail()).matches()) {
            errors.add("Email format is invalid.");
        }
        
        if (customer.getPassword() == null || customer.getPassword().length() < 6) {
            errors.add("Password must be at least 6 characters long.");
        }
        
        if (!errors.isEmpty()) {
            throw new InvalidInputException(String.join(" ", errors));
        }
    }
    
    // For testing and initialization
    public void clearAll() {
        customersMap.clear();
        idCounter.set(1);
    }
}
