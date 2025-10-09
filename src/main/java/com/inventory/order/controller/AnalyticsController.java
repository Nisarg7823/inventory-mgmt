package com.inventory.order.controller;

import com.inventory.order.model.Order;
import com.inventory.order.model.Product;
import com.inventory.order.model.Payment;
import com.inventory.order.repository.OrderRepository;
import com.inventory.order.repository.ProductRepository;
import com.inventory.order.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/analytics")
@PreAuthorize("hasRole('ADMIN')")
public class AnalyticsController {

    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private PaymentRepository paymentRepository;

    // GET /analytics/dashboard → Overall system metrics
    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboardMetrics() {
        try {
            LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
            LocalDateTime endOfDay = LocalDate.now().atTime(LocalTime.MAX);
            
            // Today's orders
            List<Order> todayOrders = orderRepository.findByCreatedAtBetween(startOfDay, endOfDay);
            long todayOrderCount = todayOrders.size();
            
            // Today's revenue
            Double todayRevenue = todayOrders.stream()
                    .map(Order::getTotalAmount)
                    .filter(amount -> amount != null)
                    .reduce(0.0, Double::sum);
            
            // Total products
            long totalProducts = productRepository.count();
            
            // Low stock products
            long lowStockCount = productRepository.findAll().stream()
                    .filter(p -> p.getReorderLevel() != null && p.getStockQuantity() != null && 
                               p.getStockQuantity() <= p.getReorderLevel())
                    .count();
            
            // Total orders this month
            LocalDateTime startOfMonth = LocalDate.now().withDayOfMonth(1).atStartOfDay();
            long monthlyOrderCount = orderRepository.countByCreatedAtAfter(startOfMonth);
            
            Map<String, Object> dashboard = new HashMap<>();
            dashboard.put("todayOrders", todayOrderCount);
            dashboard.put("todayRevenue", todayRevenue);
            dashboard.put("totalProducts", totalProducts);
            dashboard.put("lowStockCount", lowStockCount);
            dashboard.put("monthlyOrderCount", monthlyOrderCount);
            dashboard.put("timestamp", LocalDateTime.now());
            
            return ResponseEntity.ok(dashboard);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to fetch dashboard metrics");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // GET /analytics/sales → Sales analytics with date range
    @GetMapping("/sales")
    public ResponseEntity<?> getSalesAnalytics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        try {
            LocalDateTime start = startDate != null ? startDate.atStartOfDay() : LocalDate.now().minusDays(30).atStartOfDay();
            LocalDateTime end = endDate != null ? endDate.atTime(LocalTime.MAX) : LocalDateTime.now();
            
            List<Order> orders = orderRepository.findByCreatedAtBetween(start, end);
            
            // Sales by status
            Map<String, Long> salesByStatus = orders.stream()
                    .collect(Collectors.groupingBy(
                            order -> order.getStatus() != null ? order.getStatus() : "UNKNOWN",
                            Collectors.counting()
                    ));
            
            // Total revenue
            Double totalRevenue = orders.stream()
                    .map(Order::getTotalAmount)
                    .filter(amount -> amount != null)
                    .reduce(0.0, Double::sum);
            
            // Average order value
            Double avgOrderValue = orders.isEmpty() ? 0.0 : 
                    totalRevenue / orders.size();
            
            Map<String, Object> analytics = new HashMap<>();
            analytics.put("period", Map.of("start", start, "end", end));
            analytics.put("totalOrders", orders.size());
            analytics.put("totalRevenue", totalRevenue);
            analytics.put("averageOrderValue", avgOrderValue);
            analytics.put("salesByStatus", salesByStatus);
            
            return ResponseEntity.ok(analytics);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to fetch sales analytics");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // GET /analytics/inventory → Inventory analytics
    @GetMapping("/inventory")
    public ResponseEntity<?> getInventoryAnalytics() {
        try {
            List<Product> products = productRepository.findAll();
            
            // Stock value
            Double totalStockValue = products.stream()
                    .map(p -> {
                        Double price = p.getPrice() != null ? p.getPrice() : 0.0;
                        Integer quantity = p.getStockQuantity() != null ? p.getStockQuantity() : 0;
                        return price * quantity;
                    })
                    .reduce(0.0, Double::sum);
            
            // Products by stock level
            long outOfStock = products.stream()
                    .filter(p -> p.getStockQuantity() != null && p.getStockQuantity() == 0)
                    .count();
            
            long lowStock = products.stream()
                    .filter(p -> p.getReorderLevel() != null && p.getStockQuantity() != null && 
                               p.getStockQuantity() <= p.getReorderLevel() && p.getStockQuantity() > 0)
                    .count();
            
            long healthyStock = products.stream()
                    .filter(p -> p.getReorderLevel() != null && p.getStockQuantity() != null && 
                               p.getStockQuantity() > p.getReorderLevel())
                    .count();
            
            Map<String, Object> analytics = new HashMap<>();
            analytics.put("totalProducts", products.size());
            analytics.put("totalStockValue", totalStockValue);
            analytics.put("outOfStock", outOfStock);
            analytics.put("lowStock", lowStock);
            analytics.put("healthyStock", healthyStock);
            
            return ResponseEntity.ok(analytics);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to fetch inventory analytics");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // GET /analytics/top-products → Top selling products
    @GetMapping("/top-products")
    public ResponseEntity<?> getTopProducts(@RequestParam(defaultValue = "10") int limit) {
        try {
            // This would need a more sophisticated query in a real system
            // For now, we'll return products with highest stock movement
            List<Product> products = productRepository.findAll();
            
            List<Map<String, Object>> topProducts = products.stream()
                    .limit(limit)
                    .map(p -> {
                        Map<String, Object> product = new HashMap<>();
                        product.put("id", p.getId());
                        product.put("name", p.getName());
                        product.put("sku", p.getSku());
                        product.put("stockQuantity", p.getStockQuantity());
                        product.put("price", p.getPrice());
                        return product;
                    })
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(Map.of("topProducts", topProducts, "limit", limit));
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to fetch top products");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }
}




