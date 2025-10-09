package com.inventory.order.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private UUID orderId;

    @Column(nullable = false)
    private String status; // SUCCESS, FAILED

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false)
    private String paymentMethod; // e.g., CREDIT_CARD, UPI, etc.

    @Column(nullable = false, unique = true)
    private String transactionReference;

    @Column(nullable = false)
    private String notes;

    @Column
    private LocalDateTime paymentDate;

    @Column(nullable = false)
    private LocalDateTime createdAt;
}