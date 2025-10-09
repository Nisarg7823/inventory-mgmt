package com.inventory.order.dto;

import lombok.Data;

import java.util.List;
import java.util.UUID;

public class OrderDtos {
    @Data
    public static class CreateOrderRequest {
        private String username;
        private List<Item> items;
        @Data
        public static class Item {
            private UUID productId;
            private Integer quantity;
        }
    }

    @Data
    public static class UpdateOrderRequest {
        private String status; // optional
        private String shippingInfo; // reserved; not persisted in model currently
    }
}








