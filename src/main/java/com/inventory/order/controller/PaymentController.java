package com.inventory.order.controller;

import com.inventory.order.dto.InitiatePaymentRequest;
import com.inventory.order.dto.PaymentResponse;
import com.inventory.order.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    /**
     * POST /api/payments
     * Initiates a payment for the given order.
     * Body: { "orderId": "uuid", "paymentMethod": "UPI" }
     */
    @PostMapping
    public ResponseEntity<PaymentResponse> initiatePayment(
            @Valid @RequestBody InitiatePaymentRequest request,
            Authentication auth) {
        PaymentResponse response = paymentService.initiatePayment(request, auth.getName());
        return ResponseEntity.status(201).body(response);
    }

    /**
     * GET /api/payments/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getPayment(@PathVariable UUID id) {
        return ResponseEntity.ok(paymentService.getById(id));
    }

    /**
     * GET /api/payments/order/{orderId}
     * Get payment for a specific order.
     */
    @GetMapping("/order/{orderId}")
    public ResponseEntity<PaymentResponse> getPaymentByOrder(@PathVariable UUID orderId) {
        return ResponseEntity.ok(paymentService.getByOrderId(orderId));
    }

    /**
     * GET /api/payments — Admin only, all payments
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<PaymentResponse>> getAllPayments() {
        return ResponseEntity.ok(paymentService.getAllPayments());
    }

    /**
     * PUT /api/payments/{id}/process — Admin only
     * Manually mark a payment as SUCCESS or FAILED.
     * Body: { "status": "SUCCESS" } or { "status": "FAILED", "failureReason": "Card declined" }
     *
     * In a real system this would be called by a payment gateway webhook.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/process")
    public ResponseEntity<PaymentResponse> processPayment(
            @PathVariable UUID id,
            @RequestBody Map<String, String> body,
            Authentication auth) {

        String status = body.get("status");
        String failureReason = body.get("failureReason");

        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("status is required (SUCCESS or FAILED)");
        }

        PaymentResponse response = paymentService.processPayment(id, status.toUpperCase(), failureReason, auth.getName());
        return ResponseEntity.ok(response);
    }
}
