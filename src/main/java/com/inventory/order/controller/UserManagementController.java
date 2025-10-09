package com.inventory.order.controller;

import com.inventory.order.dto.ChangePasswordRequest;
import com.inventory.order.dto.RegisterRequest;
import com.inventory.order.dto.UpdateUserRequest;
import com.inventory.order.model.UserProfile;
import com.inventory.order.repository.UserProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/user")
public class UserManagementController {

    @Autowired
    private JdbcUserDetailsManager userDetailsManager;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserProfileRepository userProfileRepository;

    @PutMapping("/update")
    public ResponseEntity<?> updateUserDetails(Authentication authentication, @RequestBody UpdateUserRequest request) {
        try {
            String username = authentication.getName();
            UserProfile userProfile = userProfileRepository.findByUsername(username).orElse(null);
            if (userProfile == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "User profile not found"));
            }
            // Update profile fields
            userProfile.setEmail(request.getEmail());
            userProfile.setFirstName(request.getFirstName());
            userProfile.setLastName(request.getLastName());
            userProfile.setAddress(request.getAddress());
            userProfile.setUpdatedAt(LocalDateTime.now());
            userProfileRepository.save(userProfile);

            return ResponseEntity.ok(Map.of("message", "User profile updated successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to update details"));
        }
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getCurrentUserProfile(Authentication authentication) {
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        UserProfile userProfile = userProfileRepository.findByUsername(userDetails.getUsername()).orElse(null);

        Map<String, Object> profile = new HashMap<>();
        profile.put("username", userDetails.getUsername());
        profile.put("authorities", userDetails.getAuthorities());
        profile.put("enabled", userDetails.isEnabled());
        profile.put("accountNonExpired", userDetails.isAccountNonExpired());
        profile.put("accountNonLocked", userDetails.isAccountNonLocked());
        profile.put("credentialsNonExpired", userDetails.isCredentialsNonExpired());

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

    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        return ResponseEntity.ok(userProfileRepository.findAll());
    }

    @GetMapping("/role/{username}")
    public ResponseEntity<?> getUserRole(@PathVariable String username){
        UserDetails userDetails = userDetailsManager.loadUserByUsername(username);
//        UserDetails updatedUser = User.withUserDetails(userDetails).roles(userDetails.clone().toUpperCase()).build();
        return ResponseEntity.ok(userDetails.getAuthorities());
    }

    @GetMapping("/id/{username}")
    public ResponseEntity<?> getUserProfileByUsername(Authentication authentication, @PathVariable String username) {
        // Only allow admin or the user themselves
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        boolean isAdmin = userDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin && !userDetails.getUsername().equals(username)) {
            return ResponseEntity.status(403).body(Map.of("error", "Access denied"));
        }
        return userProfileRepository.findByUsername(username)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(404).body((UserProfile) Map.of("error", "User not found")));
    }

    @DeleteMapping("/delete-user")
    public ResponseEntity<?> deleteOwnAccount(Authentication authentication) {
        String username = authentication.getName();
        // Delete from Spring Security
        if (!userDetailsManager.userExists(username)) {
            return ResponseEntity.status(404).body(Map.of("error", "User not found"));
        }
        userDetailsManager.deleteUser(username);
        // Delete profile
        userProfileRepository.findByUsername(username).ifPresent(userProfileRepository::delete);
        return ResponseEntity.ok(Map.of("message", "Account deleted successfully"));
    }

    @PutMapping("/change-password")
    public ResponseEntity<?> changeOwnPassword(@RequestBody ChangePasswordRequest request, Authentication authentication) {
        try {
            String currentUsername = authentication.getName();
            
            // Spring Security's changePassword method validates the old password
            userDetailsManager.changePassword(request.getOldPassword(), passwordEncoder.encode(request.getNewPassword()));

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Password changed successfully");
            response.put("username", currentUsername);
            response.put("status", "success");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Failed to change password");
            response.put("message", "Invalid old password or other error: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerNewUser(@RequestBody RegisterRequest request) {
        try {
            if (userDetailsManager.userExists(request.getUsername())) {
                Map<String, Object> response = new HashMap<>();
                response.put("error", "User already exists");
                response.put("message", "Username '" + request.getUsername() + "' is already taken");
                return ResponseEntity.badRequest().body(response);
            }

            // New users get USER role by default
            org.springframework.security.core.userdetails.UserDetails user = 
                org.springframework.security.core.userdetails.User.withUsername(request.getUsername())
                    .password(passwordEncoder.encode(request.getPassword()))
                    .roles("USER") // Default role
                    .build();

            userDetailsManager.createUser(user);

            // Save user profile data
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
            response.put("message", "User registered successfully");
            response.put("username", request.getUsername());
            response.put("role", "ROLE_USER");
            response.put("status", "success");
            response.put("note", "You can now login with your credentials");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Registration failed");
            response.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/signout")
    public ResponseEntity<?> signOut() {
        // Invalidate JWT on client side by deleting it from storage (stateless)
        return ResponseEntity.ok(Map.of("message", "Signed out successfully. Please remove the token from your client."));
    }
}

// TODO: Add these endpoints to the project
// GET /me — current user + profile (alias of /profile)
// PUT /preferences — save UI/settings
// PUT /email — change email (requires re‑verify)
// POST /avatar — upload profile image
// GET /activities — recent actions/audit for user