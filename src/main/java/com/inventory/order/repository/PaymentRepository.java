package com.inventory.order.repository;

import com.inventory.order.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    Optional<Payment> findByOrderId(UUID orderId);
    List<Payment> findAllByOrderByCreatedAtDesc();
    Optional<Payment> findByTransactionReference(String transactionReference);
}
