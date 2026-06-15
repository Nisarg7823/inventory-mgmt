package com.inventory.order.controller;

import com.inventory.order.model.Product;
import com.inventory.order.repository.ProductRepository;
import com.inventory.order.service.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired private ProductRepository productRepository;
    @Autowired private AuditLogService auditLogService;

    /**
     * GET /api/products?search=keyword&category=ELECTRONICS
     */
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category) {

        if (search != null && !search.isBlank()) {
            return ResponseEntity.ok(
                    productRepository.findByNameContainingIgnoreCaseOrSkuContainingIgnoreCase(search, search));
        }
        if (category != null && !category.isBlank()) {
            return ResponseEntity.ok(productRepository.findByCategoryIgnoreCase(category));
        }
        return ResponseEntity.ok(productRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getProductById(@PathVariable UUID id) {
        return productRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(404).body((Product) null));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<Product> createProduct(@RequestBody Product product, Authentication auth) {
        Product saved = productRepository.save(product);
        auditLogService.log("PRODUCT_CREATED", auth.getName(), "PRODUCT", saved.getId(),
                "Created product: " + saved.getName() + " (SKU: " + saved.getSku() + ")");
        return ResponseEntity.status(201).body(saved);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(@PathVariable UUID id,
                                            @RequestBody Product updatedProduct,
                                            Authentication auth) {
        Optional<Product> existing = productRepository.findById(id);
        if (existing.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Product not found"));
        }
        Product product = existing.get();
        product.setName(updatedProduct.getName());
        product.setSku(updatedProduct.getSku());
        product.setDescription(updatedProduct.getDescription());
        product.setPrice(updatedProduct.getPrice());
        product.setStockQuantity(updatedProduct.getStockQuantity());
        product.setWarehouseLocation(updatedProduct.getWarehouseLocation());
        product.setReorderLevel(updatedProduct.getReorderLevel());
        product.setCategory(updatedProduct.getCategory());
        productRepository.save(product);

        auditLogService.log("PRODUCT_UPDATED", auth.getName(), "PRODUCT", id,
                "Updated product: " + product.getName());
        return ResponseEntity.ok(product);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable UUID id, Authentication auth) {
        if (!productRepository.existsById(id)) {
            return ResponseEntity.status(404).body(Map.of("error", "Product not found"));
        }
        productRepository.findById(id).ifPresent(p ->
                auditLogService.log("PRODUCT_DELETED", auth.getName(), "PRODUCT", id,
                        "Deleted product: " + p.getName()));
        productRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Product deleted successfully"));
    }
}
