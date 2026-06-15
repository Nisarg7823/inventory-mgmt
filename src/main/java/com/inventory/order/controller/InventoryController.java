package com.inventory.order.controller;

import com.inventory.order.model.InventoryMovement;
import com.inventory.order.model.Product;
import com.inventory.order.repository.InventoryMovementRepository;
import com.inventory.order.repository.ProductRepository;
import com.inventory.order.service.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    @Autowired private ProductRepository productRepository;
    @Autowired private InventoryMovementRepository movementRepository;
    @Autowired private AuditLogService auditLogService;

    @GetMapping
    public ResponseEntity<?> listInventory() {
        List<Map<String, Object>> result = productRepository.findAll().stream().map(p -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", p.getId());
            row.put("name", p.getName());
            row.put("sku", p.getSku());
            row.put("category", p.getCategory());
            row.put("stockQuantity", p.getStockQuantity());
            row.put("reorderLevel", p.getReorderLevel());
            row.put("warehouseLocation", p.getWarehouseLocation());
            row.put("lowStock", p.getReorderLevel() != null
                    && p.getStockQuantity() != null
                    && p.getStockQuantity() <= p.getReorderLevel());
            return row;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{productId}")
    public ResponseEntity<?> getInventoryForProduct(@PathVariable UUID productId) {
        return productRepository.findById(productId)
                .map(p -> {
                    Map<String, Object> data = new LinkedHashMap<>();
                    data.put("id", p.getId());
                    data.put("name", p.getName());
                    data.put("sku", p.getSku());
                    data.put("category", p.getCategory());
                    data.put("stockQuantity", p.getStockQuantity());
                    data.put("reorderLevel", p.getReorderLevel());
                    data.put("warehouseLocation", p.getWarehouseLocation());
                    data.put("lowStock", p.getReorderLevel() != null
                            && p.getStockQuantity() != null
                            && p.getStockQuantity() <= p.getReorderLevel());
                    return ResponseEntity.ok(data);
                })
                .orElseGet(() -> ResponseEntity.status(404).body(Map.of("error", "Product not found")));
    }

    @GetMapping("/history")
    public ResponseEntity<?> inventoryHistory(@RequestParam(required = false) UUID productId) {
        if (productId != null) {
            return ResponseEntity.ok(movementRepository.findByProductIdOrderByTimestampDesc(productId));
        }
        return ResponseEntity.ok(movementRepository.findAll());
    }

    @GetMapping("/low-stock")
    public ResponseEntity<?> getLowStockItems() {
        List<Map<String, Object>> result = productRepository.findAll().stream()
                .filter(p -> p.getReorderLevel() != null
                        && p.getStockQuantity() != null
                        && p.getStockQuantity() <= p.getReorderLevel())
                .map(p -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", p.getId());
                    row.put("name", p.getName());
                    row.put("sku", p.getSku());
                    row.put("stockQuantity", p.getStockQuantity());
                    row.put("reorderLevel", p.getReorderLevel());
                    row.put("deficit", p.getReorderLevel() - p.getStockQuantity());
                    return row;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/reorder")
    public ResponseEntity<?> triggerReorder(Authentication auth) {
        List<Product> lowStock = productRepository.findAll().stream()
                .filter(p -> p.getReorderLevel() != null
                        && p.getStockQuantity() != null
                        && p.getStockQuantity() <= p.getReorderLevel())
                .collect(Collectors.toList());

        for (Product p : lowStock) {
            InventoryMovement mv = InventoryMovement.builder()
                    .productId(p.getId())
                    .quantityChange(0)
                    .reason("REORDER")
                    .timestamp(LocalDateTime.now())
                    .reference("AUTO-REORDER")
                    .build();
            movementRepository.save(mv);
        }

        auditLogService.log("REORDER_TRIGGERED", auth.getName(), "INVENTORY", null,
                "Reorder triggered for " + lowStock.size() + " low-stock item(s)");

        return ResponseEntity.ok(Map.of(
                "message", "Reorder triggered for low-stock items",
                "count", lowStock.size()));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/adjust")
    @Transactional
    public ResponseEntity<?> adjustInventory(@RequestBody Map<String, Object> body, Authentication auth) {
        UUID productId = UUID.fromString(String.valueOf(body.get("productId")));
        Integer quantityChange = Integer.valueOf(String.valueOf(body.get("quantityChange")));
        String reason = body.get("reason") != null ? String.valueOf(body.get("reason")) : "ADJUSTMENT";
        String reference = body.get("reference") != null ? String.valueOf(body.get("reference")) : null;

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Product not found: " + productId));

        int current = product.getStockQuantity() == null ? 0 : product.getStockQuantity();
        int newQty = current + quantityChange;
        if (newQty < 0) {
            throw new IllegalArgumentException(
                    "Adjustment would result in negative stock. Current: " + current
                    + ", Change: " + quantityChange);
        }

        product.setStockQuantity(newQty);
        productRepository.save(product);

        InventoryMovement mv = InventoryMovement.builder()
                .productId(productId)
                .quantityChange(quantityChange)
                .reason(reason)
                .timestamp(LocalDateTime.now())
                .reference(reference)
                .build();
        movementRepository.save(mv);

        auditLogService.log("INVENTORY_ADJUSTED", auth.getName(), "PRODUCT", productId,
                "Stock adjusted by " + quantityChange + " (reason: " + reason + "). New qty: " + newQty);

        return ResponseEntity.ok(Map.of(
                "message", "Inventory adjusted",
                "productId", productId,
                "previousStock", current,
                "change", quantityChange,
                "newStock", newQty));
    }
}
