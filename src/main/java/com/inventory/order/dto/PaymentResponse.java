package com.inventory.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {
    private UUID id;
    private UUID orderId;
    private String status;
    private String paymentMethod;
    private String transactionReference;
    private Double amount;
    private String failureReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
