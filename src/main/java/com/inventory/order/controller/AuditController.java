package com.inventory.order.controller;

import com.inventory.order.model.AuditLog;
import com.inventory.order.repository.AuditLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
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
import org.springframework.format.annotation.DateTimeFormat;

@RestController
@RequestMapping("/api/audit")
@PreAuthorize("hasRole('ADMIN')")
public class AuditController {

    @Autowired
    private AuditLogRepository auditLogRepository;

    // GET /audit → List all audit logs with pagination
    @GetMapping
    public ResponseEntity<?> getAuditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        try {
            LocalDateTime start = startDate != null ? startDate.atStartOfDay() : LocalDate.now().minusDays(7).atStartOfDay();
            LocalDateTime end = endDate != null ? endDate.atTime(LocalTime.MAX) : LocalDateTime.now();
            
            List<AuditLog> logs = auditLogRepository.findByTimestampBetweenOrderByTimestampDesc(start, end);
            
            // Apply filters
            if (action != null && !action.isEmpty()) {
                logs = logs.stream()
                        .filter(log -> log.getAction() != null && log.getAction().contains(action))
                        .collect(Collectors.toList());
            }
            
            if (username != null && !username.isEmpty()) {
                logs = logs.stream()
                        .filter(log -> log.getUsername() != null && log.getUsername().contains(username))
                        .collect(Collectors.toList());
            }
            
            // Apply pagination
            int totalLogs = logs.size();
            int startIndex = page * size;
            int endIndex = Math.min(startIndex + size, totalLogs);
            
            if (startIndex >= totalLogs) {
                return ResponseEntity.ok(Map.of(
                    "logs", List.of(),
                    "pagination", Map.of(
                        "page", page,
                        "size", size,
                        "total", totalLogs,
                        "totalPages", (int) Math.ceil((double) totalLogs / size)
                    )
                ));
            }
            
            List<AuditLog> paginatedLogs = logs.subList(startIndex, endIndex);
            
            Map<String, Object> response = new HashMap<>();
            response.put("logs", paginatedLogs);
            response.put("pagination", Map.of(
                "page", page,
                "size", size,
                "total", totalLogs,
                "totalPages", (int) Math.ceil((double) totalLogs / size)
            ));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to fetch audit logs");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // GET /audit/{id} → Get specific audit log
    @GetMapping("/{id}")
    public ResponseEntity<?> getAuditLogById(@PathVariable Long id) {
        try {
            return auditLogRepository.findById(id)
                    .map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.status(404).body((AuditLog) Map.of("error", "Audit log not found")));
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to fetch audit log");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // GET /audit/user/{username} → Get audit logs for specific user
    @GetMapping("/user/{username}")
    public ResponseEntity<?> getAuditLogsByUser(
            @PathVariable String username,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        
        try {
            List<AuditLog> logs = auditLogRepository.findByUsernameOrderByTimestampDesc(username);
            
            // Apply pagination
            int totalLogs = logs.size();
            int startIndex = page * size;
            int endIndex = Math.min(startIndex + size, totalLogs);
            
            if (startIndex >= totalLogs) {
                return ResponseEntity.ok(Map.of(
                    "logs", List.of(),
                    "pagination", Map.of(
                        "page", page,
                        "size", size,
                        "total", totalLogs,
                        "totalPages", (int) Math.ceil((double) totalLogs / size)
                    )
                ));
            }
            
            List<AuditLog> paginatedLogs = logs.subList(startIndex, endIndex);
            
            Map<String, Object> response = new HashMap<>();
            response.put("logs", paginatedLogs);
            response.put("username", username);
            response.put("pagination", Map.of(
                "page", page,
                "size", size,
                "total", totalLogs,
                "totalPages", (int) Math.ceil((double) totalLogs / size)
            ));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to fetch user audit logs");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // GET /audit/action/{action} → Get audit logs for specific action
    @GetMapping("/action/{action}")
    public ResponseEntity<?> getAuditLogsByAction(
            @PathVariable String action,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        
        try {
            List<AuditLog> logs = auditLogRepository.findByActionContainingOrderByTimestampDesc(action);
            
            // Apply pagination
            int totalLogs = logs.size();
            int startIndex = page * size;
            int endIndex = Math.min(startIndex + size, totalLogs);
            
            if (startIndex >= totalLogs) {
                return ResponseEntity.ok(Map.of(
                    "logs", List.of(),
                    "pagination", Map.of(
                        "page", page,
                        "size", size,
                        "total", totalLogs,
                        "totalPages", (int) Math.ceil((double) totalLogs / size)
                    )
                ));
            }
            
            List<AuditLog> paginatedLogs = logs.subList(startIndex, endIndex);
            
            Map<String, Object> response = new HashMap<>();
            response.put("logs", paginatedLogs);
            response.put("action", action);
            response.put("pagination", Map.of(
                "page", page,
                "size", size,
                "total", totalLogs,
                "totalPages", (int) Math.ceil((double) totalLogs / size)
            ));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to fetch action audit logs");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // GET /audit/stats → Get audit statistics
    @GetMapping("/stats")
    public ResponseEntity<?> getAuditStats(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        try {
            LocalDateTime start = startDate != null ? startDate.atStartOfDay() : LocalDate.now().minusDays(30).atStartOfDay();
            LocalDateTime end = endDate != null ? endDate.atTime(LocalTime.MAX) : LocalDateTime.now();
            
            List<AuditLog> logs = auditLogRepository.findByTimestampBetween(start, end);
            
            // Actions by count
            Map<String, Long> actionsByCount = logs.stream()
                    .collect(Collectors.groupingBy(
                            log -> log.getAction() != null ? log.getAction() : "UNKNOWN",
                            Collectors.counting()
                    ));
            
            // Users by activity
            Map<String, Long> usersByActivity = logs.stream()
                    .collect(Collectors.groupingBy(
                            log -> log.getUsername() != null ? log.getUsername() : "UNKNOWN",
                            Collectors.counting()
                    ));
            
            // Activity by hour
            Map<Integer, Long> activityByHour = logs.stream()
                    .collect(Collectors.groupingBy(
                            log -> log.getTimestamp().getHour(),
                            Collectors.counting()
                    ));
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("period", Map.of("start", start, "end", end));
            stats.put("totalLogs", logs.size());
            stats.put("actionsByCount", actionsByCount);
            stats.put("usersByActivity", usersByActivity);
            stats.put("activityByHour", activityByHour);
            
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to fetch audit statistics");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // POST /audit/export → Export audit logs (ADMIN only)
    @PostMapping("/export")
    public ResponseEntity<?> exportAuditLogs(@RequestBody ExportAuditRequest request) {
        try {
            LocalDateTime start = request.getStartDate() != null ? request.getStartDate().atStartOfDay() : LocalDate.now().minusDays(30).atStartOfDay();
            LocalDateTime end = request.getEndDate() != null ? request.getEndDate().atTime(LocalTime.MAX) : LocalDateTime.now();
            
            List<AuditLog> logs = auditLogRepository.findByTimestampBetweenOrderByTimestampDesc(start, end);
            
            // Apply filters
            if (request.getAction() != null && !request.getAction().isEmpty()) {
                logs = logs.stream()
                        .filter(log -> log.getAction() != null && log.getAction().contains(request.getAction()))
                        .collect(Collectors.toList());
            }
            
            if (request.getUsername() != null && !request.getUsername().isEmpty()) {
                logs = logs.stream()
                        .filter(log -> log.getUsername() != null && log.getUsername().contains(request.getUsername()))
                        .collect(Collectors.toList());
            }
            
            // For now, return the filtered logs
            // In a real system, this would generate a CSV/Excel file
            Map<String, Object> export = new HashMap<>();
            export.put("message", "Audit logs exported successfully");
            export.put("format", request.getFormat());
            export.put("period", Map.of("start", start, "end", end));
            export.put("totalLogs", logs.size());
            export.put("logs", logs);
            
            return ResponseEntity.ok(export);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to export audit logs");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // DTO for export request
    public static class ExportAuditRequest {
        private LocalDate startDate;
        private LocalDate endDate;
        private String action;
        private String username;
        private String format; // CSV, EXCEL, JSON
        
        // Getters and setters
        public LocalDate getStartDate() { return startDate; }
        public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
        
        public LocalDate getEndDate() { return endDate; }
        public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
        
        public String getAction() { return action; }
        public void setAction(String action) { this.action = action; }
        
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        
        public String getFormat() { return format; }
        public void setFormat(String format) { this.format = format; }
    }
}




