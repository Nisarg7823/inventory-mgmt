package com.inventory.order.repository;

import com.inventory.order.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {
    List<Product> findByNameContainingIgnoreCaseOrSkuContainingIgnoreCase(String name, String sku);
    List<Product> findByCategoryIgnoreCase(String category);
    List<Product> findByStockQuantityLessThanEqual(Integer quantity);
}
