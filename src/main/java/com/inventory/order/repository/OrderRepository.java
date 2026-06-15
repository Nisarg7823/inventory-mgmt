package com.inventory.order.repository;

import com.inventory.order.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {
    List<Order> findByUsernameOrderByCreatedAtDesc(String username);
    List<Order> findByStatusOrderByCreatedAtDesc(String status);
    List<Order> findAllByOrderByCreatedAtDesc();

    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.status = 'DELIVERED'")
    Double sumRevenueFromDeliveredOrders();

    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = ?1")
    Long countByStatus(String status);
}
