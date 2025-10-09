package com.inventory.order.controller;

import com.inventory.order.model.Supplier;
import com.inventory.order.repository.SupplierRepository;
import com.inventory.order.dto.CreateSupplierRequest;
import com.inventory.order.dto.UpdateSupplierRequest;
import com.inventory.order.dto.RateSupplierRequest;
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

@RestController
@RequestMapping("/api/suppliers")
@PreAuthorize("hasRole('ADMIN')")
public class SupplierController {

    @Autowired
    private SupplierRepository supplierRepository;

    // GET /suppliers → List all suppliers
    @GetMapping
    public ResponseEntity<?> getAllSuppliers() {
        try {
            List<Supplier> suppliers = supplierRepository.findAll();
            
            Map<String, Object> response = new HashMap<>();
            response.put("suppliers", suppliers);
            response.put("totalSuppliers", suppliers.size());
            response.put("generatedAt", LocalDateTime.now());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to fetch suppliers");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // GET /suppliers/{id} → Get supplier by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getSupplierById(@PathVariable UUID id) {
        try {
            Optional<Supplier> supplier = supplierRepository.findById(id);
            if (supplier.isEmpty()) {
                return ResponseEntity.status(404).body(Map.of("error", "Supplier not found"));
            }
            
            return ResponseEntity.ok(supplier.get());
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to fetch supplier");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // POST /suppliers → Create new supplier
    @PostMapping
    public ResponseEntity<?> createSupplier(@RequestBody CreateSupplierRequest request) {
        try {
            // Validate required fields
            if (request.getName() == null || request.getName().trim().isEmpty()) {
                return ResponseEntity.status(400).body(Map.of("error", "Supplier name is required"));
            }
            
            if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
                return ResponseEntity.status(400).body(Map.of("error", "Supplier email is required"));
            }
            
            // Check if email already exists
            if (supplierRepository.existsByEmail(request.getEmail())) {
                return ResponseEntity.status(409).body(Map.of("error", "Email already exists"));
            }
            
            Supplier supplier = Supplier.builder()
                    .name(request.getName())
                    .contactPerson(request.getContactPerson())
                    .email(request.getEmail())
                    .phone(request.getPhone())
                    .address(request.getAddress())
                    .status(request.getStatus() != null ? request.getStatus() : "ACTIVE")
                    .rating(request.getRating() != null ? request.getRating() : 0.0)
                    .totalOrders(0)
                    .totalSpent(0.0)
                    .build();
            
            Supplier savedSupplier = supplierRepository.save(supplier);
            return ResponseEntity.ok(savedSupplier);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to create supplier");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // PUT /suppliers/{id} → Update supplier
    @PutMapping("/{id}")
    public ResponseEntity<?> updateSupplier(@PathVariable UUID id, @RequestBody UpdateSupplierRequest request) {
        try {
            Optional<Supplier> existingSupplier = supplierRepository.findById(id);
            if (existingSupplier.isEmpty()) {
                return ResponseEntity.status(404).body(Map.of("error", "Supplier not found"));
            }
            
            Supplier supplier = existingSupplier.get();
            
            if (request.getName() != null) supplier.setName(request.getName());
            if (request.getContactPerson() != null) supplier.setContactPerson(request.getContactPerson());
            if (request.getEmail() != null) supplier.setEmail(request.getEmail());
            if (request.getPhone() != null) supplier.setPhone(request.getPhone());
            if (request.getAddress() != null) supplier.setAddress(request.getAddress());
            if (request.getStatus() != null) supplier.setStatus(request.getStatus());
            if (request.getRating() != null) supplier.setRating(request.getRating());
            
            Supplier updatedSupplier = supplierRepository.save(supplier);
            return ResponseEntity.ok(updatedSupplier);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to update supplier");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // DELETE /suppliers/{id} → Delete supplier
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSupplier(@PathVariable UUID id) {
        try {
            if (!supplierRepository.existsById(id)) {
                return ResponseEntity.status(404).body(Map.of("error", "Supplier not found"));
            }
            
            supplierRepository.deleteById(id);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Supplier deleted successfully");
            response.put("supplierId", id);
            response.put("deletedAt", LocalDateTime.now());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to delete supplier");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // GET /suppliers/{id}/orders → Get supplier orders
    @GetMapping("/{id}/orders")
    public ResponseEntity<?> getSupplierOrders(@PathVariable UUID id) {
        try {
            // Mock data - in real system, fetch from database
            List<Map<String, Object>> orders = List.of(
                Map.of(
                    "id", UUID.randomUUID(),
                    "orderNumber", "PO-001",
                    "orderDate", LocalDateTime.now().minusDays(10),
                    "status", "DELIVERED",
                    "totalAmount", 5000.00,
                    "items", List.of("Laptop", "Mouse", "Keyboard")
                ),
                Map.of(
                    "id", UUID.randomUUID(),
                    "orderNumber", "PO-002",
                    "orderDate", LocalDateTime.now().minusDays(5),
                    "status", "IN_TRANSIT",
                    "totalAmount", 3000.00,
                    "items", List.of("Monitor", "Headphones")
                )
            );
            
            Map<String, Object> response = new HashMap<>();
            response.put("supplierId", id);
            response.put("orders", orders);
            response.put("totalOrders", orders.size());
            response.put("generatedAt", LocalDateTime.now());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to fetch supplier orders");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // GET /suppliers/{id}/performance → Get supplier performance metrics
    @GetMapping("/{id}/performance")
    public ResponseEntity<?> getSupplierPerformance(@PathVariable UUID id) {
        try {
            // Mock data - in real system, calculate from database
            Map<String, Object> performance = Map.of(
                "supplierId", id,
                "onTimeDelivery", 95.5,
                "qualityRating", 4.5,
                "costSavings", 2500.00,
                "totalOrders", 15,
                "completedOrders", 14,
                "cancelledOrders", 1,
                "averageOrderValue", 3500.00,
                "lastOrderDate", LocalDateTime.now().minusDays(5),
                "generatedAt", LocalDateTime.now()
            );
            
            return ResponseEntity.ok(performance);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to fetch supplier performance");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // POST /suppliers/{id}/rate → Rate supplier
    @PostMapping("/{id}/rate")
    public ResponseEntity<?> rateSupplier(@PathVariable UUID id, @RequestBody RateSupplierRequest request) {
        try {
            // Validate rating
            if (request.getRating() < 1 || request.getRating() > 5) {
                return ResponseEntity.status(400).body(Map.of("error", "Rating must be between 1 and 5"));
            }
            
            // In a real system, update supplier rating in database
            Map<String, Object> response = Map.of(
                "message", "Supplier rated successfully",
                "supplierId", id,
                "rating", request.getRating(),
                "comment", request.getComment(),
                "ratedAt", LocalDateTime.now()
            );
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to rate supplier");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // GET /suppliers/stats → Get supplier statistics
    @GetMapping("/stats")
    public ResponseEntity<?> getSupplierStats() {
        try {
            // Mock data - in real system, calculate from database
            Map<String, Object> stats = Map.of(
                "totalSuppliers", 25,
                "activeSuppliers", 22,
                "inactiveSuppliers", 3,
                "topRatedSuppliers", 8,
                "averageRating", 4.3,
                "totalSpent", 150000.00,
                "generatedAt", LocalDateTime.now()
            );
            
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to fetch supplier statistics");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }


}




