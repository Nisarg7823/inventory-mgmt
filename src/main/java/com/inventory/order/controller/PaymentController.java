package com.inventory.order.controller;

import com.inventory.order.model.Payment;
import com.inventory.order.model.Order;
import com.inventory.order.repository.PaymentRepository;
import com.inventory.order.repository.OrderRepository;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.stream.Collectors;
import org.springframework.format.annotation.DateTimeFormat;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @Autowired
    private PaymentRepository paymentRepository;
    
    @Autowired
    private OrderRepository orderRepository;

    // GET /payments → List all payments (ADMIN only)
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Payment>> getAllPayments() {
        return ResponseEntity.ok(paymentRepository.findAll());
    }

    // GET /payments/{id} → Get payment details
    @GetMapping("/{id}")
    public ResponseEntity<?> getPaymentById(@PathVariable UUID id) {
        Optional<Payment> payment = paymentRepository.findById(id);
        if (payment.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Payment not found"));
        }
        return ResponseEntity.ok(payment.get());
    }

    // GET /payments/order/{orderId} → Get payments for a specific order
    @GetMapping("/order/{orderId}")
    public ResponseEntity<?> getPaymentsByOrder(@PathVariable UUID orderId) {
        List<Payment> payments = paymentRepository.findByOrderId(orderId);
        return ResponseEntity.ok(payments);
    }

    // POST /payments → Create new payment
    @PostMapping
    public ResponseEntity<?> createPayment(@RequestBody CreatePaymentRequest request) {
        try {
            // Validate order exists
            Optional<Order> order = orderRepository.findById(request.getOrderId());
            if (order.isEmpty()) {
                return ResponseEntity.status(404).body(Map.of("error", "Order not found"));
            }
            
            // Validate payment amount
            if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                return ResponseEntity.status(400).body(Map.of("error", "Payment amount must be positive"));
            }
            
            Payment payment = Payment.builder()
                    .orderId(request.getOrderId())
                    .amount(request.getAmount())
                    .paymentMethod(request.getPaymentMethod())
                    .status("PENDING")
//                    .transactionId(request.getTransactionId())
//                    .paymentDate(LocalDateTime.now())
                    .build();
            
            Payment savedPayment = paymentRepository.save(payment);
            return ResponseEntity.ok(savedPayment);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to create payment");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // PUT /payments/{id}/status → Update payment status
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updatePaymentStatus(
            @PathVariable UUID id, 
            @RequestBody UpdatePaymentStatusRequest request) {
        
        try {
            Optional<Payment> paymentOpt = paymentRepository.findById(id);
            if (paymentOpt.isEmpty()) {
                return ResponseEntity.status(404).body(Map.of("error", "Payment not found"));
            }
            
//            Payment payment = paymentOpt.get();
//            payment.setStatus(request.getStatus());
//            payment.setUpdatedAt(LocalDateTime.now());
//
//            if ("COMPLETED".equals(request.getStatus())) {
//                payment.setPaymentDate(LocalDateTime.now());
//            }
            
//            Payment updatedPayment = paymentRepository.save(payment);
//            return ResponseEntity.ok(updatedPayment);
            return ResponseEntity.ok("Done");
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to update payment status");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // GET /payments/stats → Payment statistics (ADMIN only)
    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getPaymentStats(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        try {
            LocalDateTime start = startDate != null ? startDate.atStartOfDay() : LocalDate.now().minusDays(30).atStartOfDay();
            LocalDateTime end = endDate != null ? endDate.atTime(LocalTime.MAX) : LocalDateTime.now();
            
            List<Payment> payments = paymentRepository.findByPaymentDateBetween(start, end);
            
            // Total payments
            BigDecimal totalAmount = payments.stream()
                    .map(Payment::getAmount)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            // Payments by status
            Map<String, Long> paymentsByStatus = payments.stream()
                    .collect(Collectors.groupingBy(
                            payment -> payment.getStatus() != null ? payment.getStatus() : "UNKNOWN",
                            Collectors.counting()
                    ));
            
            // Payments by method
            Map<String, Long> paymentsByMethod = payments.stream()
                    .collect(Collectors.groupingBy(
                            payment -> payment.getPaymentMethod() != null ? payment.getPaymentMethod() : "UNKNOWN",
                            Collectors.counting()
                    ));
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("period", Map.of("start", start, "end", end));
            stats.put("totalPayments", payments.size());
            stats.put("totalAmount", totalAmount);
            stats.put("paymentsByStatus", paymentsByStatus);
            stats.put("paymentsByMethod", paymentsByMethod);
            
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to fetch payment statistics");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // POST /payments/{id}/refund → Process refund
    @PostMapping("/{id}/refund")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> processRefund(
            @PathVariable UUID id, 
            @RequestBody RefundRequest request) {
        
        try {
            Optional<Payment> paymentOpt = paymentRepository.findById(id);
            if (paymentOpt.isEmpty()) {
                return ResponseEntity.status(404).body(Map.of("error", "Payment not found"));
            }
            
            Payment payment = paymentOpt.get();
            
            // Validate refund amount
            if (request.getRefundAmount().compareTo(payment.getAmount()) > 0) {
                return ResponseEntity.status(400).body(Map.of("error", "Refund amount cannot exceed payment amount"));
            }
            
            // Create refund payment record
            Payment refund = Payment.builder()
                    .orderId(payment.getOrderId())
                    .amount(request.getRefundAmount().negate()) // Negative amount for refund
                    .paymentMethod("REFUND")
                    .status("COMPLETED")
//                    .transactionId("REFUND-" + payment.getTransactionId())
                    .createdAt(LocalDateTime.now())
                    .notes("Refund: " + request.getReason())
                    .build();
            
            Payment savedRefund = paymentRepository.save(refund);
            
            // Update original payment status if full refund
            if (request.getRefundAmount().compareTo(payment.getAmount()) == 0) {
                payment.setStatus("REFUNDED");
                paymentRepository.save(payment);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Refund processed successfully");
            response.put("refund", savedRefund);
            response.put("originalPayment", payment);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to process refund");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // DTOs for request/response
    @Setter
    @Getter
    public static class CreatePaymentRequest {
        // Getters and setters
        private UUID orderId;
        private BigDecimal amount;
        private String paymentMethod;
        private String transactionId;

    }

    @Setter
    @Getter
    public static class UpdatePaymentStatusRequest {
        private String status;

    }

    @Setter
    @Getter
    public static class RefundRequest {
        private BigDecimal refundAmount;
        private String reason;

    }
}




