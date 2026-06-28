package com.inventory.order.controller;

import com.inventory.order.dto.BulkCreateUsersRequest;
import com.inventory.order.dto.ChangePasswordRequest;
import com.inventory.order.dto.CreateUserRequest;
import com.inventory.order.service.AnalyticsService;
import com.inventory.order.service.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired private JdbcUserDetailsManager userDetailsManager;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private AuditLogService auditLogService;
    @Autowired private AnalyticsService analyticsService;

    // ─── User Management ────────────────────────────────────────────────

    @PostMapping("/users")
    public ResponseEntity<?> createUser(@RequestBody CreateUserRequest request) {
        if (userDetailsManager.userExists(request.getUsername())) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "User already exists",
                    "message", "Username '" + request.getUsername() + "' is already taken"));
        }
        UserDetails user = User.withUsername(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .roles(request.getRole().toUpperCase())
                .build();
        userDetailsManager.createUser(user);
        return ResponseEntity.ok(Map.of(
                "message", "User created successfully",
                "username", request.getUsername(),
                "role", "ROLE_" + request.getRole().toUpperCase(),
                "status", "success"));
    }

    @DeleteMapping("/users/{username}")
    public ResponseEntity<?> deleteUser(@PathVariable String username) {
        if (!userDetailsManager.userExists(username)) {
            return ResponseEntity.notFound().build();
        }
        if ("admin".equals(username)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Cannot delete the admin user"));
        }
        userDetailsManager.deleteUser(username);
        return ResponseEntity.ok(Map.of("message", "User deleted", "username", username));
    }

    @PutMapping("/users/{username}/password")
    public ResponseEntity<?> changePassword(@PathVariable String username,
                                             @RequestBody ChangePasswordRequest request) {
        if (!userDetailsManager.userExists(username)) {
            return ResponseEntity.notFound().build();
        }
        userDetailsManager.changePassword(request.getOldPassword(),
                passwordEncoder.encode(request.getNewPassword()));
        return ResponseEntity.ok(Map.of("message", "Password changed", "username", username));
    }

    @PostMapping("/users/bulk")
    public ResponseEntity<?> createBulkUsers(@RequestBody BulkCreateUsersRequest request) {
        int successful = 0, failed = 0;
        for (CreateUserRequest ur : request.getUsers()) {
            try {
                if (!userDetailsManager.userExists(ur.getUsername())) {
                    UserDetails u = User.withUsername(ur.getUsername())
                            .password(passwordEncoder.encode(ur.getPassword()))
                            .roles(ur.getRole().toUpperCase())
                            .build();
                    userDetailsManager.createUser(u);
                    successful++;
                } else {
                    failed++;
                }
            } catch (Exception e) {
                failed++;
            }
        }
        return ResponseEntity.ok(Map.of(
                "message", "Bulk user creation completed",
                "successful", successful,
                "failed", failed,
                "total", request.getUsers().size()));
    }

    // ─── Analytics ──────────────────────────────────────────────────────

    @GetMapping("/analytics")
    public ResponseEntity<?> getAnalytics() {
        return ResponseEntity.ok(analyticsService.getAnalytics());
    }

    // ─── Audit Logs ─────────────────────────────────────────────────────

    @GetMapping("/audit-logs")
    public ResponseEntity<?> getAuditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        Page<?> logs = auditLogService.getAll(page, size);
        Map<String, Object> response = new HashMap<>();
        response.put("content", logs.getContent());
        response.put("totalElements", logs.getTotalElements());
        response.put("totalPages", logs.getTotalPages());
        response.put("currentPage", page);
        response.put("pageSize", size);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/audit-logs/user/{username}")
    public ResponseEntity<?> getAuditLogsByUser(@PathVariable String username) {
        return ResponseEntity.ok(auditLogService.getByUser(username));
    }
}
