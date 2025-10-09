package com.inventory.order.repository;

import com.inventory.order.model.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SupplierRepository extends JpaRepository<Supplier, UUID> {
    
    // Find supplier by email
    Optional<Supplier> findByEmail(String email);
    
    // Find suppliers by status
    List<Supplier> findByStatus(String status);
    
    // Find suppliers by name containing (case insensitive)
    List<Supplier> findByNameContainingIgnoreCase(String name);
    
    // Find suppliers by contact person containing (case insensitive)
    List<Supplier> findByContactPersonContainingIgnoreCase(String contactPerson);
    
    // Find suppliers by email containing (case insensitive)
    List<Supplier> findByEmailContainingIgnoreCase(String email);
    
    // Find suppliers by name or contact person or email containing (case insensitive)
    List<Supplier> findByNameContainingIgnoreCaseOrContactPersonContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String name, String contactPerson, String email);
    
    // Find suppliers by rating greater than or equal to
    List<Supplier> findByRatingGreaterThanEqual(Double rating);
    
    // Find suppliers by status and rating greater than or equal to
    List<Supplier> findByStatusAndRatingGreaterThanEqual(String status, Double rating);
    
    // Check if supplier exists by email
    boolean existsByEmail(String email);
    
    // Count suppliers by status
    long countByStatus(String status);
    
    // Count suppliers by rating greater than or equal to
    long countByRatingGreaterThanEqual(Double rating);
} 