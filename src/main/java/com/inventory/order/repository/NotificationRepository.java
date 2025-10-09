package com.inventory.order.repository;

import com.inventory.order.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {
    
    // Find notifications by type
    List<Notification> findByType(String type);
    
    // Find notifications by severity
    List<Notification> findBySeverity(String severity);
    
    // Find notifications by type and severity
    List<Notification> findByTypeAndSeverity(String type, String severity);
    
    // Find active notifications
    List<Notification> findByIsActiveTrue();
    
    // Find read notifications
    List<Notification> findByIsReadTrue();
    
    // Find unread notifications
    List<Notification> findByIsReadFalse();
    
    // Find active and unread notifications
    List<Notification> findByIsActiveTrueAndIsReadFalse();
    
    // Find notifications by product ID
    List<Notification> findByProductId(UUID productId);
    
    // Find notifications by type and product ID
    List<Notification> findByTypeAndProductId(String type, UUID productId);
    
    // Find notifications created after a specific timestamp
    List<Notification> findByTimestampAfter(LocalDateTime timestamp);
    
    // Find notifications by type created after a specific timestamp
    List<Notification> findByTypeAndTimestampAfter(String type, LocalDateTime timestamp);
    
    // Count unread notifications
    long countByIsReadFalse();
    
    // Count notifications by type
    long countByType(String type);
    
    // Count notifications by severity
    long countBySeverity(String severity);
} 