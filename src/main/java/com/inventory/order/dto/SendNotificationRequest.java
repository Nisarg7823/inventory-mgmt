package com.inventory.order.dto;

import lombok.Data;
import java.util.List;

@Data
public class SendNotificationRequest {
    private String message;
    private String severity; // INFO, WARNING, HIGH, CRITICAL
    private List<String> recipients;
} 