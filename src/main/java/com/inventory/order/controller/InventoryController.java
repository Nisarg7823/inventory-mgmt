package com.inventory.order.controller;

import com.inventory.order.model.InventoryMovement;
import com.inventory.order.model.Product;
import com.inventory.order.repository.InventoryMovementRepository;
import com.inventory.order.repository.ProductRepository;
import org.hibernate.type.descriptor.java.ObjectJavaType;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryMovementRepository movementRepository;

    // GET /inventory → List all inventory items with current stock, reorder levels
    @GetMapping
    public ResponseEntity<?> listInventory() {
        List<Map<String, Object>> result = productRepository.findAll().stream().map(p -> {
            Map<String, Object> row = new HashMap<>();
            row.put("id", p.getId());
            row.put("name", p.getName());
            row.put("sku", p.getSku());
            row.put("stockQuantity", p.getStockQuantity());
            row.put("reorderLevel", p.getReorderLevel());
            row.put("lowStock", p.getReorderLevel() != null && p.getStockQuantity() != null && p.getStockQuantity() <= p.getReorderLevel());
            return row;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    // Check stock for a specific product
    @GetMapping("/{productId}")
    public ResponseEntity<?> getInventoryForProduct(@PathVariable UUID productId) {
        return productRepository.findById(productId)
                .map(p -> Map.of(
                        "id", p.getId(),
                        "name", p.getName(),
                        "sku", p.getSku(),
                        "stockQuantity", p.getStockQuantity(),
                        "reorderLevel", p.getReorderLevel(),
                        "lowStock", p.getReorderLevel() != null && p.getStockQuantity() != null && p.getStockQuantity() <= p.getReorderLevel()
                ))
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(404).body(Map.of("error", "Product not found")));
    }

    // Trigger a reorder for low-stock items
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/reorder")
    public ResponseEntity<?> triggerReorder() {
        List<Product> lowStock = productRepository.findAll().stream()
                .filter(p -> p.getReorderLevel() != null && p.getStockQuantity() != null && p.getStockQuantity() <= p.getReorderLevel())
                .collect(Collectors.toList());

        // For now, just record a movement with reason REORDER (no external integration)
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
        return ResponseEntity.ok(Map.of("message", "Reorder triggered for low-stock items", "count", lowStock.size()));
    }

    // GET /inventory/history → View stock change history (inbound/outbound movements)
    @GetMapping("/history")
    public ResponseEntity<?> inventoryHistory(@RequestParam(required = false) UUID productId) {
        if (productId != null) {
            return ResponseEntity.ok(movementRepository.findByProductIdOrderByTimestampDesc(productId));
        }
        return ResponseEntity.ok(movementRepository.findAll());
    }

    // POST /inventory/adjust → Manual stock adjustments with reason
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/adjust")
    public ResponseEntity<?> adjustInventory(@RequestBody Map<String, Object> body) {
        UUID productId = UUID.fromString(String.valueOf(body.get("productId")));
        Integer quantityChange = Integer.valueOf(String.valueOf(body.get("quantityChange")));
        String reason = String.valueOf(body.get("reason"));

        Optional<Product> productOpt = productRepository.findById(productId);
        if (productOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Product not found"));
        }
        Product product = productOpt.get();
        int newQty = (product.getStockQuantity() == null ? 0 : product.getStockQuantity()) + quantityChange;
        if (newQty < 0) newQty = 0; // don't allow negative inventory
        product.setStockQuantity(newQty);
        productRepository.save(product);

        InventoryMovement mv = InventoryMovement.builder()
                .productId(productId)
                .quantityChange(quantityChange)
                .reason(reason == null ? "ADJUSTMENT" : reason)
                .timestamp(LocalDateTime.now())
                .build();
        movementRepository.save(mv);

        return ResponseEntity.ok(Map.of("message", "Inventory adjusted", "newStock", newQty));
    }

//    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/low-stock")
    public ResponseEntity<?> getLowStockInventory(){
        try{
            List<Product> lowStock = productRepository.findAll().stream()
                    .filter(p -> p.getReorderLevel() != null && p.getStockQuantity() != null && p.getStockQuantity() <= p.getReorderLevel())
                    .collect(Collectors.toList());


            List<HashMap<String, Object>> ret = new ArrayList<>();
            for (Product product: lowStock){
                HashMap<String, Object> lowQty = new HashMap<>();
                lowQty.put("id", product.getId());
                lowQty.put("name", product.getName());
                lowQty.put("sku", product.getSku());
                lowQty.put("stockQuantity", product.getStockQuantity());
                lowQty.put("reorderLevel", product.getReorderLevel());
                lowQty.put("lowStock", product.getReorderLevel() != null && product.getStockQuantity() != null && product.getStockQuantity() <= product.getReorderLevel());

                ret.add(lowQty);
            }
            return ResponseEntity.ok(ret);

        }
        catch (Exception e){
            HashMap<String, String> error = new HashMap<>();
            error.put("Error", "Error occured while fetching data." );
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }
}

// TODO: Add these endpoints to the project
// GET /inventory/low-stock — below reorder level --> DONE
// GET /inventory/valuation — total stock value
// POST /inventory/reserve and /inventory/release — stock reservation for carts/orders
// POST /inventory/transfer — move between warehouseLocations
// POST /inventory/cycle-count — record counts (adjust deltas)
// GET /inventory/movements — filter by productId,reason,dateRange,page,size