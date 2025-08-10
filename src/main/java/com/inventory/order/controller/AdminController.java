package com.inventory.order.controller;

import com.inventory.order.dto.BulkCreateUsersRequest;
import com.inventory.order.dto.ChangePasswordRequest;
import com.inventory.order.dto.CreateUserRequest;
import org.springframework.beans.factory.annotation.Autowired;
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

    @Autowired
    private JdbcUserDetailsManager userDetailsManager;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/users")
    public ResponseEntity<?> createUser(@RequestBody CreateUserRequest request) {
        try {
            if (userDetailsManager.userExists(request.getUsername())) {
                Map<String, Object> response = new HashMap<>();
                response.put("error", "User already exists");
                response.put("message", "Username '" + request.getUsername() + "' is already taken");
                return ResponseEntity.badRequest().body(response);
            }

            UserDetails user = User.withUsername(request.getUsername())
                    .password(passwordEncoder.encode(request.getPassword()))
                    .roles(request.getRole().toUpperCase())
                    .build();

            userDetailsManager.createUser(user);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "User created successfully");
            response.put("username", request.getUsername());
            response.put("role", "ROLE_" + request.getRole().toUpperCase());
            response.put("status", "success");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Failed to create user");
            response.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @DeleteMapping("/users/{username}")
    public ResponseEntity<?> deleteUser(@PathVariable String username) {
        try {
            if (!userDetailsManager.userExists(username)) {
                Map<String, Object> response = new HashMap<>();
                response.put("error", "User not found");
                response.put("message", "Username '" + username + "' does not exist");
                return ResponseEntity.notFound().build();
            }

            if (username.equals("admin")) {
                Map<String, Object> response = new HashMap<>();
                response.put("error", "Cannot delete admin user");
                response.put("message", "Admin user cannot be deleted for security reasons");
                return ResponseEntity.badRequest().body(response);
            }

            userDetailsManager.deleteUser(username);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "User deleted successfully");
            response.put("username", username);
            response.put("status", "success");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Failed to delete user");
            response.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PutMapping("/users/{username}/password")
    public ResponseEntity<?> changePassword(@PathVariable String username, @RequestBody ChangePasswordRequest request) {
        try {
            if (!userDetailsManager.userExists(username)) {
                Map<String, Object> response = new HashMap<>();
                response.put("error", "User not found");
                response.put("message", "Username '" + username + "' does not exist");
                return ResponseEntity.notFound().build();
            }

            userDetailsManager.changePassword(request.getOldPassword(), passwordEncoder.encode(request.getNewPassword()));

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Password changed successfully");
            response.put("username", username);
            response.put("status", "success");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Failed to change password");
            response.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/users/bulk")
    public ResponseEntity<?> createBulkUsers(@RequestBody BulkCreateUsersRequest request) {
        Map<String, Object> response = new HashMap<>();
        int successful = 0;
        int failed = 0;

        for (CreateUserRequest userRequest : request.getUsers()) {
            try {
                if (!userDetailsManager.userExists(userRequest.getUsername())) {
                    UserDetails user = User.withUsername(userRequest.getUsername())
                            .password(passwordEncoder.encode(userRequest.getPassword()))
                            .roles(userRequest.getRole().toUpperCase())
                            .build();
                    userDetailsManager.createUser(user);
                    successful++;
                } else {
                    failed++;
                }
            } catch (Exception e) {
                failed++;
            }
        }

        response.put("message", "Bulk user creation completed");
        response.put("successful", successful);
        response.put("failed", failed);
        response.put("total", request.getUsers().size());

        return ResponseEntity.ok(response);
    }

}

