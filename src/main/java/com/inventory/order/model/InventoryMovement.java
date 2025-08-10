package com.inventory.order.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "inventory_movements")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryMovement {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private UUID productId;

    @Column(nullable = false)
    private Integer quantityChange; // positive for inbound, negative for outbound

    @Column(nullable = false)
    private String reason; // PURCHASE, SALE, ADJUSTMENT, REORDER, etc.

    @Column(nullable = false)
    private LocalDateTime timestamp;

    private String reference; // optional external reference

    @PrePersist
    protected void onCreate() {
        if (timestamp == null) {
            timestamp = LocalDateTime.now();
        }
    }
}
