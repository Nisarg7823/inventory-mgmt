package com.inventory.order.controller;

import com.inventory.order.model.Product;
import com.inventory.order.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private ProductRepository productRepository;

    // GET /notifications → Get all active notifications (ADMIN only)
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAllNotifications() {
        try {
            List<Map<String, Object>> notifications = generateSystemNotifications();
            return ResponseEntity.ok(Map.of("notifications", notifications, "count", notifications.size()));
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to fetch notifications");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // GET /notifications/low-stock → Get low stock notifications
    @GetMapping("/low-stock")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getLowStockNotifications() {
        try {
            List<Product> lowStockProducts = productRepository.findAll().stream()
                    .filter(p -> p.getReorderLevel() != null && p.getStockQuantity() != null && 
                               p.getStockQuantity() <= p.getReorderLevel())
                    .collect(Collectors.toList());
            
            List<Map<String, Object>> notifications = lowStockProducts.stream()
                    .map(p -> {
                        Map<String, Object> notification = new HashMap<>();
                        notification.put("type", "LOW_STOCK");
                        notification.put("severity", "HIGH");
                        notification.put("message", "Product " + p.getName() + " is low on stock");
                        notification.put("productId", p.getId());
                        notification.put("productName", p.getName());
                        notification.put("currentStock", p.getStockQuantity());
                        notification.put("reorderLevel", p.getReorderLevel());
                        notification.put("timestamp", LocalDateTime.now());
                        return notification;
                    })
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(Map.of("notifications", notifications, "count", notifications.size()));
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to fetch low stock notifications");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // GET /notifications/out-of-stock → Get out of stock notifications
    @GetMapping("/out-of-stock")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getOutOfStockNotifications() {
        try {
            List<Product> outOfStockProducts = productRepository.findAll().stream()
                    .filter(p -> p.getStockQuantity() != null && p.getStockQuantity() == 0)
                    .collect(Collectors.toList());
            
            List<Map<String, Object>> notifications = outOfStockProducts.stream()
                    .map(p -> {
                        Map<String, Object> notification = new HashMap<>();
                        notification.put("type", "OUT_OF_STOCK");
                        notification.put("severity", "CRITICAL");
                        notification.put("message", "Product " + p.getName() + " is out of stock");
                        notification.put("productId", p.getId());
                        notification.put("productName", p.getName());
                        notification.put("currentStock", p.getStockQuantity());
                        notification.put("timestamp", LocalDateTime.now());
                        return notification;
                    })
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(Map.of("notifications", notifications, "count", notifications.size()));
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to fetch out of stock notifications");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // GET /notifications/system → Get system health notifications
    @GetMapping("/system")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getSystemNotifications() {
        try {
            List<Map<String, Object>> notifications = generateSystemHealthNotifications();
            return ResponseEntity.ok(Map.of("notifications", notifications, "count", notifications.size()));
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to fetch system notifications");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // POST /notifications/acknowledge → Acknowledge a notification
    @PostMapping("/acknowledge")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> acknowledgeNotification(@RequestBody AcknowledgeRequest request) {
        try {
            // In a real system, this would mark the notification as acknowledged
            // For now, we'll just return a success message
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Notification acknowledged successfully");
            response.put("notificationId", request.getNotificationId());
            response.put("acknowledgedAt", LocalDateTime.now());
            response.put("acknowledgedBy", request.getUsername());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to acknowledge notification");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // POST /notifications/send → Send a custom notification
    @PostMapping("/send")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> sendCustomNotification(@RequestBody SendNotificationRequest request) {
        try {
            // In a real system, this would send the notification to users
            // For now, we'll just return a success message
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Custom notification sent successfully");
            response.put("notification", Map.of(
                "type", "CUSTOM",
                "severity", request.getSeverity(),
                "message", request.getMessage(),
                "recipients", request.getRecipients(),
                "sentAt", LocalDateTime.now()
            ));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to send custom notification");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // GET /notifications/summary → Get notification summary
    @GetMapping("/summary")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getNotificationSummary() {
        try {
            List<Product> lowStockProducts = productRepository.findAll().stream()
                    .filter(p -> p.getReorderLevel() != null && p.getStockQuantity() != null && 
                               p.getStockQuantity() <= p.getReorderLevel())
                    .collect(Collectors.toList());
            
            List<Product> outOfStockProducts = productRepository.findAll().stream()
                    .filter(p -> p.getStockQuantity() != null && p.getStockQuantity() == 0)
                    .collect(Collectors.toList());
            
            Map<String, Object> summary = new HashMap<>();
            summary.put("totalNotifications", lowStockProducts.size() + outOfStockProducts.size());
            summary.put("lowStockCount", lowStockProducts.size());
            summary.put("outOfStockCount", outOfStockProducts.size());
            summary.put("criticalCount", outOfStockProducts.size());
            summary.put("highCount", lowStockProducts.size());
            summary.put("timestamp", LocalDateTime.now());
            
            return ResponseEntity.ok(summary);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to fetch notification summary");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // Helper methods
    private List<Map<String, Object>> generateSystemNotifications() {
        List<Map<String, Object>> notifications = new ArrayList<>();
        
        // Add low stock notifications
        List<Product> lowStockProducts = productRepository.findAll().stream()
                .filter(p -> p.getReorderLevel() != null && p.getStockQuantity() != null && 
                           p.getStockQuantity() <= p.getReorderLevel())
                .collect(Collectors.toList());
        
        for (Product p : lowStockProducts) {
            Map<String, Object> notification = new HashMap<>();
            notification.put("type", "LOW_STOCK");
            notification.put("severity", "HIGH");
            notification.put("message", "Product " + p.getName() + " is low on stock");
            notification.put("productId", p.getId());
            notification.put("productName", p.getName());
            notification.put("currentStock", p.getStockQuantity());
            notification.put("reorderLevel", p.getReorderLevel());
            notification.put("timestamp", LocalDateTime.now());
            notifications.add(notification);
        }
        
        // Add out of stock notifications
        List<Product> outOfStockProducts = productRepository.findAll().stream()
                .filter(p -> p.getStockQuantity() != null && p.getStockQuantity() == 0)
                .collect(Collectors.toList());
        
        for (Product p : outOfStockProducts) {
            Map<String, Object> notification = new HashMap<>();
            notification.put("type", "OUT_OF_STOCK");
            notification.put("severity", "CRITICAL");
            notification.put("message", "Product " + p.getName() + " is out of stock");
            notification.put("productId", p.getId());
            notification.put("productName", p.getName());
            notification.put("currentStock", p.getStockQuantity());
            notification.put("timestamp", LocalDateTime.now());
            notifications.add(notification);
        }
        
        return notifications;
    }

    private List<Map<String, Object>> generateSystemHealthNotifications() {
        List<Map<String, Object>> notifications = new ArrayList<>();
        
        // Add system health notifications
        Map<String, Object> systemHealth = new HashMap<>();
        systemHealth.put("type", "SYSTEM_HEALTH");
        systemHealth.put("severity", "INFO");
        systemHealth.put("message", "System is running normally");
        systemHealth.put("timestamp", LocalDateTime.now());
        notifications.add(systemHealth);
        
        return notifications;
    }

    // DTOs for request/response
    public static class AcknowledgeRequest {
        private String notificationId;
        private String username;
        
        public String getNotificationId() { return notificationId; }
        public void setNotificationId(String notificationId) { this.notificationId = notificationId; }
        
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
    }

    public static class SendNotificationRequest {
        private String message;
        private String severity; // INFO, WARNING, HIGH, CRITICAL
        private List<String> recipients;
        
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        
        public String getSeverity() { return severity; }
        public void setSeverity(String severity) { this.severity = severity; }
        
        public List<String> getRecipients() { return recipients; }
        public void setRecipients(List<String> recipients) { this.recipients = recipients; }
    }
}




