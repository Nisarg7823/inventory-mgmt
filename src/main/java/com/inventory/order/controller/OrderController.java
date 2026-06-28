package com.inventory.order.controller;

import com.inventory.order.dto.CreateOrderRequest;
import com.inventory.order.dto.OrderResponse;
import com.inventory.order.dto.UpdateOrderStatusRequest;
import com.inventory.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * GET /api/orders
     * Admin: all orders (optionally filtered by status or username)
     * User: their own orders only
     */
    @GetMapping
    public ResponseEntity<List<OrderResponse>> getOrders(
            Authentication auth,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String username) {

        boolean isAdmin = isAdmin(auth);

        if (isAdmin) {
            if (status != null && !status.isBlank()) {
                return ResponseEntity.ok(orderService.getOrdersByStatus(status.toUpperCase()));
            }
            if (username != null && !username.isBlank()) {
                return ResponseEntity.ok(orderService.getOrdersByUser(username));
            }
            return ResponseEntity.ok(orderService.getAllOrders());
        }

        // Non-admin: always scoped to their own username
        return ResponseEntity.ok(orderService.getOrdersByUser(auth.getName()));
    }

    /**
     * GET /api/orders/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable UUID id, Authentication auth) {
        OrderResponse order = orderService.getById(id);

        // Non-admin can only view their own orders
        if (!isAdmin(auth) && !auth.getName().equals(order.getUsername())) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(order);
    }

    /**
     * POST /api/orders
     * Create a new order. Inventory is reserved atomically.
     * Body: { "items": [{ "productId": "uuid", "quantity": 2 }] }
     */
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            Authentication auth) {

        // Non-admin: force username to authenticated user
        if (!isAdmin(auth)) {
            request.setUsername(auth.getName());
        }

        OrderResponse created = orderService.createOrder(request, auth.getName());
        return ResponseEntity.status(201).body(created);
    }

    /**
     * PUT /api/orders/{id}/status  — Admin only
     * Update order status with state machine validation.
     * Body: { "status": "SHIPPED" }
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateOrderStatusRequest request,
            Authentication auth) {

        OrderResponse updated = orderService.updateStatus(id, request.getStatus().toUpperCase(), auth.getName());
        return ResponseEntity.ok(updated);
    }

    /**
     * POST /api/orders/{id}/cancel
     * User can cancel their own order. Admin can cancel any.
     * Cancelled orders release their reserved inventory.
     */
    @PostMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable UUID id, Authentication auth) {
        OrderResponse order = orderService.getById(id);

        if (!isAdmin(auth) && !auth.getName().equals(order.getUsername())) {
            return ResponseEntity.status(403).build();
        }

        OrderResponse cancelled = orderService.cancelOrder(id, auth.getName());
        return ResponseEntity.ok(cancelled);
    }

    private boolean isAdmin(Authentication auth) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
