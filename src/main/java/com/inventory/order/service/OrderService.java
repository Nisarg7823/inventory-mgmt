package com.inventory.order.service;

import com.inventory.order.dto.CreateOrderRequest;
import com.inventory.order.dto.OrderResponse;
import com.inventory.order.model.Order;
import com.inventory.order.model.OrderItem;
import com.inventory.order.model.Product;
import com.inventory.order.repository.OrderRepository;
import com.inventory.order.repository.ProductRepository;
import com.inventory.order.repository.InventoryMovementRepository;
import com.inventory.order.model.InventoryMovement;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderService {

    // Valid state transitions — key = current state, value = allowed next states
    private static final Map<String, Set<String>> TRANSITIONS = Map.of(
            "CREATED",          Set.of("PAYMENT_PENDING", "CANCELLED"),
            "PAYMENT_PENDING",  Set.of("CONFIRMED", "FAILED", "CANCELLED"),
            "CONFIRMED",        Set.of("SHIPPED", "CANCELLED"),
            "SHIPPED",          Set.of("DELIVERED"),
            "DELIVERED",        Set.of(),
            "CANCELLED",        Set.of(),
            "FAILED",           Set.of("PAYMENT_PENDING", "CANCELLED")
    );

    @Autowired private OrderRepository orderRepository;
    @Autowired private ProductRepository productRepository;
    @Autowired private InventoryMovementRepository movementRepository;
    @Autowired private AuditLogService auditLogService;

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request, String actingUser) {
        List<CreateOrderRequest.OrderItemRequest> items = request.getItems();
        System.out.println(items);
        // 1. Validate all products exist and have sufficient stock
        List<Product> products = new ArrayList<>();
        for (CreateOrderRequest.OrderItemRequest itemReq : items) {
            System.out.println(itemReq.getProductId());
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Product not found: " + itemReq.getProductId()));

            if (product.getStockQuantity() < itemReq.getQuantity()) {
                throw new IllegalArgumentException(
                        "Insufficient stock for product '" + product.getName() +
                        "'. Available: " + product.getStockQuantity() +
                        ", Requested: " + itemReq.getQuantity());
            }
            products.add(product);
        }

        // 2. Build order
        String orderUsername = (request.getUsername() != null && !request.getUsername().isBlank())
                ? request.getUsername() : actingUser;

        Order order = Order.builder()
                .username(orderUsername)
                .status("CREATED")
                .totalAmount(0.0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .items(new ArrayList<>())
                .build();

        double total = 0.0;

        // 3. Reserve stock and build order items
        for (int i = 0; i < items.size(); i++) {
            CreateOrderRequest.OrderItemRequest itemReq = items.get(i);
            Product product = products.get(i);

            // Deduct stock
            product.setStockQuantity(product.getStockQuantity() - itemReq.getQuantity());
            productRepository.save(product);

            // Record inventory movement
            InventoryMovement movement = InventoryMovement.builder()
                    .productId(product.getId())
                    .quantityChange(-itemReq.getQuantity())
                    .reason("SALE")
                    .timestamp(LocalDateTime.now())
                    .build();
            movementRepository.save(movement);

            // Build order item
            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .productId(product.getId())
                    .quantity(itemReq.getQuantity())
                    .priceAtPurchase(product.getPrice())
                    .build();

            order.getItems().add(orderItem);
            total += product.getPrice() * itemReq.getQuantity();
        }

        order.setTotalAmount(total);
        Order saved = orderRepository.save(order);

        auditLogService.log("ORDER_CREATED", actingUser, "ORDER", saved.getId(),
                "Order created with " + items.size() + " item(s), total=$" + total);

        return buildOrderResponse(saved, products);
    }

    @Transactional
    public OrderResponse updateStatus(UUID orderId, String newStatus, String actingUser) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found: " + orderId));

        String currentStatus = order.getStatus();
        Set<String> allowed = TRANSITIONS.getOrDefault(currentStatus, Set.of());

        if (!allowed.contains(newStatus)) {
            throw new IllegalStateException(
                    "Cannot transition order from " + currentStatus + " to " + newStatus +
                    ". Allowed transitions: " + allowed);
        }

        // If cancelling from CONFIRMED or CREATED — release inventory
        if ("CANCELLED".equals(newStatus) &&
                (("CREATED".equals(currentStatus) || "CONFIRMED".equals(currentStatus) ||
                  "PAYMENT_PENDING".equals(currentStatus)))) {
            releaseInventory(order, actingUser);
        }

        order.setStatus(newStatus);
        order.setUpdatedAt(LocalDateTime.now());
        Order saved = orderRepository.save(order);

        auditLogService.log("ORDER_STATUS_UPDATED", actingUser, "ORDER", orderId,
                currentStatus + " -> " + newStatus);

        return buildOrderResponse(saved, null);
    }

    @Transactional
    public OrderResponse cancelOrder(UUID orderId, String actingUser) {
        return updateStatus(orderId, "CANCELLED", actingUser);
    }

    private void releaseInventory(Order order, String actingUser) {
        for (OrderItem item : order.getItems()) {
            productRepository.findById(item.getProductId()).ifPresent(product -> {
                product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
                productRepository.save(product);

                InventoryMovement movement = InventoryMovement.builder()
                        .productId(product.getId())
                        .quantityChange(item.getQuantity())
                        .reason("CANCELLATION_RETURN")
                        .timestamp(LocalDateTime.now())
                        .reference("ORDER-" + order.getId())
                        .build();
                movementRepository.save(movement);
            });
        }
    }

    public OrderResponse getById(UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found: " + orderId));
        return buildOrderResponse(order, null);
    }

    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc()
                .stream().map(o -> buildOrderResponse(o, null)).collect(Collectors.toList());
    }

    public List<OrderResponse> getOrdersByUser(String username) {
        return orderRepository.findByUsernameOrderByCreatedAtDesc(username)
                .stream().map(o -> buildOrderResponse(o, null)).collect(Collectors.toList());
    }

    public List<OrderResponse> getOrdersByStatus(String status) {
        return orderRepository.findByStatusOrderByCreatedAtDesc(status)
                .stream().map(o -> buildOrderResponse(o, null)).collect(Collectors.toList());
    }

    private OrderResponse buildOrderResponse(Order order, List<Product> productHints) {
        // Build a product lookup map from hints if provided
        Map<UUID, Product> productMap = new HashMap<>();
        if (productHints != null) {
            productHints.forEach(p -> productMap.put(p.getId(), p));
        }

        List<OrderResponse.OrderItemResponse> itemResponses = order.getItems().stream().map(item -> {
            Product p = productMap.get(item.getProductId());
            if (p == null) {
                p = productRepository.findById(item.getProductId()).orElse(null);
            }
            return OrderResponse.OrderItemResponse.builder()
                    .id(item.getId())
                    .productId(item.getProductId())
                    .productName(p != null ? p.getName() : "Unknown")
                    .productSku(p != null ? p.getSku() : "")
                    .quantity(item.getQuantity())
                    .priceAtPurchase(item.getPriceAtPurchase())
                    .subtotal(item.getPriceAtPurchase() * item.getQuantity())
                    .build();
        }).collect(Collectors.toList());

        return OrderResponse.builder()
                .id(order.getId())
                .username(order.getUsername())
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .items(itemResponses)
                .build();
    }
}
