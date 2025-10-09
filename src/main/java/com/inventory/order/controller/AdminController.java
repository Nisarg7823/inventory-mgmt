package com.inventory.order.controller;

import com.inventory.order.dto.BulkCreateUsersRequest;
import com.inventory.order.dto.ChangePasswordRequest;
import com.inventory.order.dto.CreateUserRequest;
import com.inventory.order.dto.ModifyUserRole;
import com.inventory.order.model.UserProfile;
import com.inventory.order.repository.UserProfileRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private JdbcUserDetailsManager userDetailsManager;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserProfileRepository userProfileRepository;


    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    @GetMapping("/get-all-users")
    public ResponseEntity<?> getAllUsers(){
        try{
            List<UserProfile> allUsers = userProfileRepository.findAll();
            return ResponseEntity.ok(allUsers);
        }
        catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Failed to create user");
            response.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/add-user")
    public ResponseEntity<?> createUser(@RequestBody CreateUserRequest request) {
        try {
            if (!StringUtils.hasText(request.getUsername()) || !StringUtils.hasText(request.getPassword()) || !StringUtils.hasText(request.getRole())) {
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid input", "message", "Username, password, and role must not be empty."));
            }
            if (request.getPassword().length() < 6) {
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid password", "message", "Password must be at least 6 characters long."));
            }
            if (userDetailsManager.userExists(request.getUsername())) {
                // User already exists, return a 409 Conflict status with a clear message
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("error", "User already exists",
                                "message", "Username '" + request.getUsername() + "' is already taken"));
            }

            UserDetails user = User.withUsername(request.getUsername())
                    .password(passwordEncoder.encode(request.getPassword()))
                    .roles(request.getRole().toUpperCase())
                    .build();

            userDetailsManager.createUser(user);

            UserProfile profile = UserProfile.builder()
                    .username(request.getUsername())
                    .email(request.getEmail())
                    .firstName(request.getFirstName())
                    .lastName(request.getLastName())
                    .address(request.getAddress())
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();
            userProfileRepository.save(profile);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "User created successfully");
            response.put("username", request.getUsername());
            // Convert authorities to a simple list of strings for a cleaner API response
            response.put("roles", user.getAuthorities().stream()
                    .map(auth -> auth.getAuthority())
                    .collect(Collectors.toList()));
            response.put("status", "success");

            return ResponseEntity.status(HttpStatus.CREATED).body(response); // Use 201 Created status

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

    @GetMapping("/users/{username}")
    public ResponseEntity<?> getUser(@PathVariable String username){
        try{
        if (!userDetailsManager.userExists(username)) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "User not found");
            response.put("message", "Username '" + username + "' does not exist");
            return ResponseEntity.notFound().build();
        }
        UserProfile userProfile =  userProfileRepository.findByUsername(username).orElse(null);
        Map<String, Object> profile = new HashMap<>();

        if (userProfile != null) {
            profile.put("email", userProfile.getEmail());
            profile.put("firstName", userProfile.getFirstName());
            profile.put("lastName", userProfile.getLastName());
            profile.put("address", userProfile.getAddress());
            profile.put("createdAt", userProfile.getCreatedAt());
            profile.put("updatedAt", userProfile.getUpdatedAt());
        }
        return ResponseEntity.ok(profile);
        }
        catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Failed to fetch user");
            response.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PutMapping("/users/{username}/roles")
    public ResponseEntity<?> updateUserRole(@PathVariable String username, @RequestBody ModifyUserRole newRole){
        try{
            if (!userDetailsManager.userExists(username)) {
                Map<String, Object> response = new HashMap<>();
                response.put("error", "User not found");
                response.put("message", "Username '" + username + "' does not exist");
                return ResponseEntity.notFound().build();
            }

            UserDetails userDetails = userDetailsManager.loadUserByUsername(username);
            UserDetails updatedUser = User.withUserDetails(userDetails)
                    .roles(newRole.getRole().toUpperCase())
                    .build();
            System.out.println("Reaching");

            userDetailsManager.updateUser(updatedUser);
            Map<String, Object> updatedUserRole = new HashMap<>();

            UserDetails userData = userDetailsManager.loadUserByUsername(username);

            if (userData != null) {
                updatedUserRole.put("Username", userData.getUsername());
                updatedUserRole.put("Role", userData.getAuthorities().toArray());
            }
            return ResponseEntity.ok(updatedUserRole);
        }
        catch (Exception e){
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Failed to modify user role");
            response.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

}


// TODO: Add these endpoints to the project
// GET /users — list with page,size,sort,query,role,enabled --> DONE
// GET /users/{username} — details --> DONE
// PUT /users/{username}/roles — update roles --> DONE
// PATCH /users/{username}/enable — enable/disable
// POST /users/import and GET /users/export — CSV import/export
// GET /audit — filter by user,entityType,dateRange

