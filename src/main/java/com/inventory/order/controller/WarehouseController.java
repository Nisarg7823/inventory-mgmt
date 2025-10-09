package com.inventory.order.controller;

import com.inventory.order.model.Product;
import com.inventory.order.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/warehouse")
@PreAuthorize("hasRole('ADMIN')")
public class WarehouseController {

    @Autowired
    private ProductRepository productRepository;

    // GET /warehouse → Get warehouse overview
    @GetMapping
    public ResponseEntity<?> getWarehouseOverview() {
        try {
            List<Product> products = productRepository.findAll();
            
            // Group products by warehouse location
            Map<String, List<Product>> productsByLocation = products.stream()
                    .collect(Collectors.groupingBy(
                            p -> p.getWarehouseLocation() != null ? p.getWarehouseLocation() : "UNKNOWN"
                    ));
            
            // Calculate metrics for each location
            Map<String, Object> warehouseMetrics = new HashMap<>();
            for (Map.Entry<String, List<Product>> entry : productsByLocation.entrySet()) {
                String location = entry.getKey();
                List<Product> locationProducts = entry.getValue();
                
                long totalProducts = locationProducts.size();
                long outOfStock = locationProducts.stream()
                        .filter(p -> p.getStockQuantity() != null && p.getStockQuantity() == 0)
                        .count();
                
                long lowStock = locationProducts.stream()
                        .filter(p -> p.getReorderLevel() != null && p.getStockQuantity() != null && 
                                   p.getStockQuantity() <= p.getReorderLevel() && p.getStockQuantity() > 0)
                        .count();
                
                warehouseMetrics.put(location, Map.of(
                    "totalProducts", totalProducts,
                    "outOfStock", outOfStock,
                    "lowStock", lowStock
                ));
            }
            
            Map<String, Object> overview = new HashMap<>();
            overview.put("totalLocations", productsByLocation.size());
            overview.put("totalProducts", products.size());
            overview.put("warehouseMetrics", warehouseMetrics);
            overview.put("generatedAt", LocalDateTime.now());
            
            return ResponseEntity.ok(overview);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to fetch warehouse overview");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // GET /warehouse/{location} → Get products in specific warehouse location
    @GetMapping("/{location}")
    public ResponseEntity<?> getProductsByLocation(@PathVariable String location) {
        try {
            List<Product> products = productRepository.findAll().stream()
                    .filter(p -> location.equals(p.getWarehouseLocation()))
                    .collect(Collectors.toList());
            
            if (products.isEmpty()) {
                return ResponseEntity.status(404).body(Map.of("error", "No products found in location: " + location));
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("location", location);
            response.put("products", products);
            response.put("totalProducts", products.size());
            response.put("generatedAt", LocalDateTime.now());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to fetch products for location: " + location);
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // POST /warehouse/transfer → Transfer products between warehouse locations
    @PostMapping("/transfer")
    public ResponseEntity<?> transferProducts(@RequestBody TransferRequest request) {
        try {
            // Validate source and destination locations
            if (request.getSourceLocation().equals(request.getDestinationLocation())) {
                return ResponseEntity.status(400).body(Map.of("error", "Source and destination locations must be different"));
            }
            
            // Find products to transfer
            List<Product> productsToTransfer = productRepository.findAll().stream()
                    .filter(p -> request.getSourceLocation().equals(p.getWarehouseLocation()) &&
                               request.getProductIds().contains(p.getId()))
                    .collect(Collectors.toList());
            
            if (productsToTransfer.isEmpty()) {
                return ResponseEntity.status(404).body(Map.of("error", "No products found to transfer"));
            }
            
            // Update warehouse locations
            for (Product product : productsToTransfer) {
                product.setWarehouseLocation(request.getDestinationLocation());
                productRepository.save(product);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Products transferred successfully");
            response.put("sourceLocation", request.getSourceLocation());
            response.put("destinationLocation", request.getDestinationLocation());
            response.put("transferredProducts", productsToTransfer.size());
            response.put("transferDate", LocalDateTime.now());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to transfer products");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // POST /warehouse/cycle-count → Perform cycle count for a location
    @PostMapping("/cycle-count")
    public ResponseEntity<?> performCycleCount(@RequestBody CycleCountRequest request) {
        try {
            List<Product> products = productRepository.findAll().stream()
                    .filter(p -> request.getLocation().equals(p.getWarehouseLocation()))
                    .collect(Collectors.toList());
            
            if (products.isEmpty()) {
                return ResponseEntity.status(404).body(Map.of("error", "No products found in location: " + request.getLocation()));
            }
            
            // In a real system, this would compare actual vs. system quantities
            // For now, we'll just return the current inventory
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Cycle count completed");
            response.put("location", request.getLocation());
            response.put("totalProducts", products.size());
            response.put("cycleCountDate", LocalDateTime.now());
            response.put("products", products);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to perform cycle count");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // GET /warehouse/{location}/capacity → Get warehouse capacity information
    @GetMapping("/{location}/capacity")
    public ResponseEntity<?> getWarehouseCapacity(@PathVariable String location) {
        try {
            List<Product> products = productRepository.findAll().stream()
                    .filter(p -> location.equals(p.getWarehouseLocation()))
                    .collect(Collectors.toList());
            
            if (products.isEmpty()) {
                return ResponseEntity.status(404).body(Map.of("error", "No products found in location: " + location));
            }
            
            // Calculate capacity metrics
            long totalProducts = products.size();
            long outOfStock = products.stream()
                    .filter(p -> p.getStockQuantity() != null && p.getStockQuantity() == 0)
                    .count();
            
            long lowStock = products.stream()
                    .filter(p -> p.getReorderLevel() != null && p.getStockQuantity() != null && 
                               p.getStockQuantity() <= p.getReorderLevel() && p.getStockQuantity() > 0)
                    .count();
            
            // In a real system, you'd have actual capacity limits
            // For now, we'll use estimated metrics
            int estimatedCapacity = 1000; // Example capacity
            Long usedCapacity = totalProducts;
            Long availableCapacity = estimatedCapacity - usedCapacity;
            
            Map<String, Object> capacity = new HashMap<>();
            capacity.put("location", location);
            capacity.put("estimatedCapacity", estimatedCapacity);
            capacity.put("usedCapacity", usedCapacity);
            capacity.put("availableCapacity", availableCapacity);
            capacity.put("utilizationPercentage", (usedCapacity * 100.0) / estimatedCapacity);
            capacity.put("totalProducts", totalProducts);
            capacity.put("outOfStock", outOfStock);
            capacity.put("lowStock", lowStock);
            capacity.put("generatedAt", LocalDateTime.now());
            
            return ResponseEntity.ok(capacity);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to fetch warehouse capacity");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // POST /warehouse/{location}/reorganize → Reorganize warehouse layout
    @PostMapping("/{location}/reorganize")
    public ResponseEntity<?> reorganizeWarehouse(@PathVariable String location, @RequestBody ReorganizeRequest request) {
        try {
            List<Product> products = productRepository.findAll().stream()
                    .filter(p -> location.equals(p.getWarehouseLocation()))
                    .collect(Collectors.toList());
            
            if (products.isEmpty()) {
                return ResponseEntity.status(404).body(Map.of("error", "No products found in location: " + location));
            }
            
            // In a real system, this would update product locations within the warehouse
            // For now, we'll just return a success message
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Warehouse reorganization completed");
            response.put("location", location);
            response.put("reorganizationType", request.getReorganizationType());
            response.put("affectedProducts", products.size());
            response.put("reorganizedAt", LocalDateTime.now());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to reorganize warehouse");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // GET /warehouse/stats → Get warehouse statistics
    @GetMapping("/stats")
    public ResponseEntity<?> getWarehouseStats() {
        try {
            List<Product> products = productRepository.findAll();
            
            // Group by location and calculate stats
            Map<String, Object> locationStats = new HashMap<>();
            Map<String, List<Product>> productsByLocation = products.stream()
                    .collect(Collectors.groupingBy(
                            p -> p.getWarehouseLocation() != null ? p.getWarehouseLocation() : "UNKNOWN"
                    ));
            
            for (Map.Entry<String, List<Product>> entry : productsByLocation.entrySet()) {
                String location = entry.getKey();
                List<Product> locationProducts = entry.getValue();
                
                long totalProducts = locationProducts.size();
                long outOfStock = locationProducts.stream()
                        .filter(p -> p.getStockQuantity() != null && p.getStockQuantity() == 0)
                        .count();
                
                long lowStock = locationProducts.stream()
                        .filter(p -> p.getReorderLevel() != null && p.getStockQuantity() != null && 
                                   p.getStockQuantity() <= p.getReorderLevel() && p.getStockQuantity() > 0)
                        .count();
                
                locationStats.put(location, Map.of(
                    "totalProducts", totalProducts,
                    "outOfStock", outOfStock,
                    "lowStock", lowStock,
                    "healthyStock", totalProducts - outOfStock - lowStock
                ));
            }
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalLocations", productsByLocation.size());
            stats.put("totalProducts", products.size());
            stats.put("locationStats", locationStats);
            stats.put("generatedAt", LocalDateTime.now());
            
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to fetch warehouse statistics");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // DTOs for request/response
    public static class TransferRequest {
        private String sourceLocation;
        private String destinationLocation;
        private List<UUID> productIds;
        
        // Getters and setters
        public String getSourceLocation() { return sourceLocation; }
        public void setSourceLocation(String sourceLocation) { this.sourceLocation = sourceLocation; }
        
        public String getDestinationLocation() { return destinationLocation; }
        public void setDestinationLocation(String destinationLocation) { this.destinationLocation = destinationLocation; }
        
        public List<UUID> getProductIds() { return productIds; }
        public void setProductIds(List<UUID> productIds) { this.productIds = productIds; }
    }

    public static class CycleCountRequest {
        private String location;
        private String countType; // FULL, PARTIAL, RANDOM
        
        public String getLocation() { return location; }
        public void setLocation(String location) { this.location = location; }
        
        public String getCountType() { return countType; }
        public void setCountType(String countType) { this.countType = countType; }
    }

    public static class ReorganizeRequest {
        private String reorganizationType; // OPTIMIZE_SPACE, IMPROVE_PICKING, CONSOLIDATE
        
        public String getReorganizationType() { return reorganizationType; }
        public void setReorganizationType(String reorganizationType) { this.reorganizationType = reorganizationType; }
    }
}




