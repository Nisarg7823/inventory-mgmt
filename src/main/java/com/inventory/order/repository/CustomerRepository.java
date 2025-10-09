package com.inventory.order.repository;

import com.inventory.order.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, UUID> {
    
    // Find customer by email
    Optional<Customer> findByEmail(String email);
    
    // Find customers by status
    List<Customer> findByStatus(String status);
    
    // Find customers by customer type
    List<Customer> findByCustomerType(String customerType);
    
    // Find customers by status and customer type
    List<Customer> findByStatusAndCustomerType(String status, String customerType);
    
    // Find customers by first name containing (case insensitive)
    List<Customer> findByFirstNameContainingIgnoreCase(String firstName);
    
    // Find customers by last name containing (case insensitive)
    List<Customer> findByLastNameContainingIgnoreCase(String lastName);
    
    // Find customers by email containing (case insensitive)
    List<Customer> findByEmailContainingIgnoreCase(String email);
    
    // Find customers by first name or last name or email containing (case insensitive)
    List<Customer> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String firstName, String lastName, String email);
    
    // Find customers by first name or last name or email containing (case insensitive) with pagination
    org.springframework.data.domain.Page<Customer> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String firstName, String lastName, String email, org.springframework.data.domain.Pageable pageable);
    
    // Check if customer exists by email
    boolean existsByEmail(String email);
    
    // Count customers by status
    long countByStatus(String status);
    
    // Count customers by customer type
    long countByCustomerType(String customerType);
} 