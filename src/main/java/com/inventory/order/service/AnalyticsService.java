package com.inventory.order.service;

import com.inventory.order.repository.OrderRepository;
import com.inventory.order.repository.PaymentRepository;
import com.inventory.order.repository.ProductRepository;
import com.inventory.order.repository.UserProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AnalyticsService {

    @Autowired private OrderRepository orderRepository;
    @Autowired private PaymentRepository paymentRepository;
    @Autowired private ProductRepository productRepository;
    @Autowired private UserProfileRepository userProfileRepository;

    public Map<String, Object> getAnalytics() {
        Map<String, Object> stats = new HashMap<>();

        long totalOrders = orderRepository.count();
        Double revenue = orderRepository.sumRevenueFromDeliveredOrders();

        long lowStockCount = productRepository.findAll().stream()
                .filter(p -> p.getReorderLevel() != null
                        && p.getStockQuantity() != null
                        && p.getStockQuantity() <= p.getReorderLevel())
                .count();

        long outOfStockCount = productRepository.findByStockQuantityLessThanEqual(0).size();

        stats.put("totalOrders", totalOrders);
        stats.put("totalRevenue", revenue != null ? revenue : 0.0);
        stats.put("totalProducts", productRepository.count());
        stats.put("totalUsers", userProfileRepository.count());
        stats.put("lowStockCount", lowStockCount);
        stats.put("outOfStockCount", outOfStockCount);
        stats.put("pendingOrders", orderRepository.countByStatus("CREATED") + orderRepository.countByStatus("PAYMENT_PENDING"));
        stats.put("confirmedOrders", orderRepository.countByStatus("CONFIRMED"));
        stats.put("shippedOrders", orderRepository.countByStatus("SHIPPED"));
        stats.put("deliveredOrders", orderRepository.countByStatus("DELIVERED"));
        stats.put("cancelledOrders", orderRepository.countByStatus("CANCELLED"));
        stats.put("failedOrders", orderRepository.countByStatus("FAILED"));
        stats.put("systemStatus", "Online");

        return stats;
    }
}
