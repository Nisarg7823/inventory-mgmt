package com.inventory.order.repository;

import com.inventory.order.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    
    // Find audit logs between two timestamps, ordered by timestamp descending
    List<AuditLog> findByTimestampBetweenOrderByTimestampDesc(LocalDateTime start, LocalDateTime end);
    
    // Find audit logs between two timestamps
    List<AuditLog> findByTimestampBetween(LocalDateTime start, LocalDateTime end);
    
    // Find audit logs by username, ordered by timestamp descending
    List<AuditLog> findByUsernameOrderByTimestampDesc(String username);
    
    // Find audit logs by action containing the specified text, ordered by timestamp descending
    List<AuditLog> findByActionContainingOrderByTimestampDesc(String action);
    
    // Find audit logs by entity type
    List<AuditLog> findByEntityType(String entityType);
    
    // Find audit logs by entity ID
    List<AuditLog> findByEntityId(UUID entityId);
    
    // Find audit logs by username and action
    List<AuditLog> findByUsernameAndAction(String username, String action);
    
    // Find audit logs by username and entity type
    List<AuditLog> findByUsernameAndEntityType(String username, String entityType);
}



