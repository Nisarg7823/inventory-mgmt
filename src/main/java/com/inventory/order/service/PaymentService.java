package com.inventory.order.service;

import com.inventory.order.dto.InitiatePaymentRequest;
import com.inventory.order.dto.PaymentResponse;
import com.inventory.order.model.Order;
import com.inventory.order.model.Payment;
import com.inventory.order.repository.OrderRepository;
import com.inventory.order.repository.PaymentRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PaymentService {

    @Autowired private PaymentRepository paymentRepository;
    @Autowired private OrderRepository orderRepository;
    @Autowired private OrderService orderService;
    @Autowired private AuditLogService auditLogService;

    @Transactional
    public PaymentResponse initiatePayment(InitiatePaymentRequest request, String actingUser) {
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new EntityNotFoundException("Order not found: " + request.getOrderId()));

        // Only CREATED or FAILED orders can initiate payment
        if (!"CREATED".equals(order.getStatus()) && !"FAILED".equals(order.getStatus())) {
            throw new IllegalStateException(
                    "Cannot initiate payment for order in status: " + order.getStatus());
        }

        // Check no pending payment already exists
        paymentRepository.findByOrderId(order.getId()).ifPresent(existing -> {
            if ("PENDING".equals(existing.getStatus())) {
                throw new IllegalStateException("A pending payment already exists for this order.");
            }
        });

        String txRef = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Payment payment = Payment.builder()
                .orderId(order.getId())
                .status("PENDING")
                .paymentMethod(request.getPaymentMethod())
                .transactionReference(txRef)
                .amount(order.getTotalAmount())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Payment saved = paymentRepository.save(payment);

        // Move order to PAYMENT_PENDING
        orderService.updateStatus(order.getId(), "PAYMENT_PENDING", actingUser);

        auditLogService.log("PAYMENT_INITIATED", actingUser, "PAYMENT", saved.getId(),
                "Payment initiated for order " + order.getId() + " via " + request.getPaymentMethod());

        return toResponse(saved);
    }

    @Transactional
    public PaymentResponse processPayment(UUID paymentId, String newStatus, String failureReason, String actingUser) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new EntityNotFoundException("Payment not found: " + paymentId));

        if (!"PENDING".equals(payment.getStatus())) {
            throw new IllegalStateException("Payment is not in PENDING state. Current: " + payment.getStatus());
        }

        if (!"SUCCESS".equals(newStatus) && !"FAILED".equals(newStatus)) {
            throw new IllegalArgumentException("Payment status must be SUCCESS or FAILED");
        }

        payment.setStatus(newStatus);
        payment.setFailureReason(failureReason);
        payment.setUpdatedAt(LocalDateTime.now());
        Payment saved = paymentRepository.save(payment);

        // Update order status based on payment outcome
        String orderNewStatus = "SUCCESS".equals(newStatus) ? "CONFIRMED" : "FAILED";
        orderService.updateStatus(payment.getOrderId(), orderNewStatus, actingUser);

        auditLogService.log("PAYMENT_" + newStatus, actingUser, "PAYMENT", paymentId,
                "Payment " + newStatus + " for order " + payment.getOrderId()
                + (failureReason != null ? ". Reason: " + failureReason : ""));

        return toResponse(saved);
    }

    public PaymentResponse getByOrderId(UUID orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new EntityNotFoundException("No payment found for order: " + orderId));
        return toResponse(payment);
    }

    public PaymentResponse getById(UUID paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new EntityNotFoundException("Payment not found: " + paymentId));
        return toResponse(payment);
    }

    public List<PaymentResponse> getAllPayments() {
        return paymentRepository.findAllByOrderByCreatedAtDesc()
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    private PaymentResponse toResponse(Payment p) {
        return PaymentResponse.builder()
                .id(p.getId())
                .orderId(p.getOrderId())
                .status(p.getStatus())
                .paymentMethod(p.getPaymentMethod())
                .transactionReference(p.getTransactionReference())
                .amount(p.getAmount())
                .failureReason(p.getFailureReason())
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }
}
