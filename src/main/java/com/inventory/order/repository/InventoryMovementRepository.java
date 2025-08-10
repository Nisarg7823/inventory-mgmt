package com.inventory.order.repository;

import com.inventory.order.model.InventoryMovement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InventoryMovementRepository extends JpaRepository<InventoryMovement, UUID> {
    List<InventoryMovement> findByProductIdOrderByTimestampDesc(UUID productId);
}
