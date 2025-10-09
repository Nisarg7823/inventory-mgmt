package com.inventory.order.controller;

import com.inventory.order.dto.OrderDtos.CreateOrderRequest;
import com.inventory.order.dto.OrderDtos.UpdateOrderRequest;
import com.inventory.order.model.InventoryMovement;
import com.inventory.order.model.Order;
import com.inventory.order.model.OrderItem;
import com.inventory.order.model.Product;
import com.inventory.order.repository.InventoryMovementRepository;
import com.inventory.order.repository.OrderItemRepository;
import com.inventory.order.repository.OrderRepository;
import com.inventory.order.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired private OrderRepository orderRepository;
    @Autowired private OrderItemRepository orderItemRepository;
    @Autowired private ProductRepository productRepository;
    @Autowired private InventoryMovementRepository movementRepository;

    // GET /orders → List all orders (with filters like status/date)
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<?> listOrders(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        List<Order> orders;
        if (status != null) {
            orders = orderRepository.findByStatus(status);
        } else if (startDate != null && endDate != null) {
            LocalDateTime start = startDate.atStartOfDay();
            LocalDateTime end = endDate.plusDays(1).atStartOfDay().minusSeconds(1);
            orders = orderRepository.findByCreatedAtBetween(start, end);
        } else {
            orders = orderRepository.findAll();
        }
        return ResponseEntity.ok(orders);
    }

    // GET /orders/{id} → Get order details
    @GetMapping("/{id}")
    public ResponseEntity<?> getOrder(@PathVariable UUID id) {
        Optional<Order> order = orderRepository.findById(id);
        if (order.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Order not found"));
        }
        return ResponseEntity.ok(order.get());
    }

    // POST /orders → Create new order (reduces stock)
    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody CreateOrderRequest req) {
        if (req.getItems() == null || req.getItems().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Order must contain at least one item"));
        }
        // Validate stock
        Map<UUID, Integer> requested = req.getItems().stream()
                .collect(Collectors.toMap(CreateOrderRequest.Item::getProductId, CreateOrderRequest.Item::getQuantity, Integer::sum));
        for (Map.Entry<UUID, Integer> e : requested.entrySet()) {
            Product p = productRepository.findById(e.getKey()).orElse(null);
            if (p == null) return ResponseEntity.status(404).body(Map.of("error", "Product not found: " + e.getKey()));
            int stock = p.getStockQuantity() == null ? 0 : p.getStockQuantity();
            if (stock < e.getValue()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Insufficient stock for product: " + p.getSku()));
            }
        }
        // Create order
        Order order = Order.builder()
                .username(req.getUsername())
                .status("PENDING")
                .totalAmount(0.0)
                .createdAt(LocalDateTime.now())
                .build();
        order = orderRepository.save(order);

        double total = 0.0;
        List<OrderItem> items = new ArrayList<>();
        for (CreateOrderRequest.Item it : req.getItems()) {
            Product p = productRepository.findById(it.getProductId()).orElseThrow();
            // reduce stock
            int newQty = (p.getStockQuantity() == null ? 0 : p.getStockQuantity()) - it.getQuantity();
            p.setStockQuantity(Math.max(newQty, 0));
            productRepository.save(p);
            // record movement
            movementRepository.save(InventoryMovement.builder()
                    .productId(p.getId())
                    .quantityChange(-it.getQuantity())
                    .reason("SALE")
                    .timestamp(LocalDateTime.now())
                    .reference("ORDER:" + order.getId())
                    .build());
            // add item
            OrderItem item = OrderItem.builder()
                    .order(order)
                    .productId(p.getId())
                    .quantity(it.getQuantity())
                    .priceAtPurchase(p.getPrice())
                    .build();
            items.add(item);
            total += (p.getPrice() == null ? 0.0 : p.getPrice()) * it.getQuantity();
        }
        orderItemRepository.saveAll(items);
        order.setItems(items);
        order.setTotalAmount(total);
        orderRepository.save(order);

        return ResponseEntity.ok(order);
    }

    // PUT /orders/{id} → Update order details (e.g., shipping info)
    @PutMapping("/{id}")
    public ResponseEntity<?> updateOrder(@PathVariable UUID id, @RequestBody UpdateOrderRequest req) {
        Optional<Order> existing = orderRepository.findById(id);
        if (existing.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Order not found"));
        }
        Order order = existing.get();
        if (req.getStatus() != null) {
            order.setStatus(req.getStatus());
        }
        // shippingInfo not persisted; reserved for future implementation
        orderRepository.save(order);
        return ResponseEntity.ok(order);
    }
}

// TODO: Add these endpoints to the project
// GET /orders — add username,page,size,sort,status,dateRange
// GET /orders/{id}/items — items only
// POST /orders/{id}/cancel — cancel (restock if needed)
// POST /orders/{id}/ship and /deliver — status transitions
// POST /orders/{id}/refund — initiate refund (with payment link)
// POST /orders/{id}/items — add line; PUT/DELETE for item updates/removal
// POST /orders/{id}/duplicate — re-order
// GET /orders/stats — KPIs (by status/date)







