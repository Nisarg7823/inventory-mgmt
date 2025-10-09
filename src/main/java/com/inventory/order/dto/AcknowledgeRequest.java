package com.inventory.order.dto;

import lombok.Data;

@Data
public class AcknowledgeRequest {
    private String notificationId;
    private String username;
} 