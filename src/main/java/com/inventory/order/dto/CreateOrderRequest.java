package com.inventory.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class CreateOrderRequest {

    // username is taken from the authenticated principal — not from the request body
    // Admin can optionally supply a different username
    private String username;

    @NotEmpty(message = "Order must contain at least one item")
    @Valid
    private List<OrderItemRequest> items;

    @Data
    public static class OrderItemRequest {
        @NotNull(message = "productId is required")
        private UUID productId;

        @NotNull
        @Positive(message = "quantity must be positive")
        private Integer quantity;
    }
}
