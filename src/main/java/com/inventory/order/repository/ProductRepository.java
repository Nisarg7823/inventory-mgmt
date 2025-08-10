package com.inventory.order.repository;

import com.inventory.order.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {
    // Custom queries if needed
}
