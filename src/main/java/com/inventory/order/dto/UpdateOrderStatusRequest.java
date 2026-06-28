package com.inventory.order.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateOrderStatusRequest {

    @NotBlank(message = "status is required")
    private String status; // CONFIRMED, SHIPPED, DELIVERED, CANCELLED, FAILED
}
