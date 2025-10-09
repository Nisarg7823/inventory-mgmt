package com.inventory.order.repository;

import com.inventory.order.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    
    // Find payments by order ID
    List<Payment> findByOrderId(UUID orderId);
    
    // Find payments by status
    List<Payment> findByStatus(String status);
    
    // Find payments by payment method
    List<Payment> findByPaymentMethod(String paymentMethod);
    
    // Find payment by transaction reference
    Optional<Payment> findByTransactionReference(String transactionReference);
    
    // Find payments by order ID and status
    List<Payment> findByOrderIdAndStatus(UUID orderId, String status);
    
    // Find payments by payment method and status
    List<Payment> findByPaymentMethodAndStatus(String paymentMethod, String status);
    
    // Find payments created between two timestamps
    List<Payment> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    
    // Find payments created after a specific timestamp
    List<Payment> findByCreatedAtAfter(LocalDateTime timestamp);
    
    // Find payments created before a specific timestamp
    List<Payment> findByCreatedAtBefore(LocalDateTime timestamp);
    
    // Find payments by order ID, ordered by creation date descending
    List<Payment> findByOrderIdOrderByCreatedAtDesc(UUID orderId);
    
    // Find successful payments by order ID
    List<Payment> findByOrderIdAndStatusOrderByCreatedAtDesc(UUID orderId, String status);
    
    // Check if payment exists by transaction reference
    boolean existsByTransactionReference(String transactionReference);
    
    // Count payments by status
    long countByStatus(String status);
    
    // Count payments by payment method
    long countByPaymentMethod(String paymentMethod);

    List<Payment> findByPaymentDateBetween(LocalDateTime start, LocalDateTime end);
}



