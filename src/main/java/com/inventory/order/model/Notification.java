package com.inventory.order.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private String type; // LOW_STOCK, OUT_OF_STOCK, SYSTEM_ALERT, MAINTENANCE

    @Column(nullable = false)
    private String severity; // CRITICAL, HIGH, MEDIUM, LOW

    @Column(nullable = false)
    private String message;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    private UUID productId;

    private String productName;

    private Integer currentStock;

    private Integer reorderLevel;

    @Column(nullable = false)
    private Boolean isRead;

    @Column(nullable = false)
    private Boolean isActive;

    @PrePersist
    protected void onCreate() {
        timestamp = LocalDateTime.now();
        if (isRead == null) isRead = false;
        if (isActive == null) isActive = true;
    }
} 