package com.inventory.order.controller;

import com.inventory.order.auth.JwtUtils;
import com.inventory.order.dto.LoginResponse;
import com.inventory.order.model.Users;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
public class AuthController {

    @Autowired AuthenticationManager authenticationManager;
    @Autowired JwtUtils jwtUtils;

    /**
     * POST /signin  (original)
     * POST /api/auth/login  (frontend default path)
     * Both accept: { "username": "...", "password": "..." }
     */
    @PostMapping({"/signin", "/api/auth/login"})
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody Users loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(), loginRequest.getPassword()));

            SecurityContextHolder.getContext().setAuthentication(authentication);
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String jwt = jwtUtils.generateTokenFromUsername(userDetails);

            List<String> roles = userDetails.getAuthorities().stream()
                    .map(item -> item.getAuthority())
                    .collect(Collectors.toList());

            return ResponseEntity.ok(new LoginResponse(userDetails.getUsername(), roles, jwt));

        } catch (BadCredentialsException e) {
            Map<String, Object> err = new HashMap<>();
            err.put("error", "Invalid credentials");
            err.put("message", "Username or password is incorrect");
            err.put("status", 401);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(err);
        } catch (AuthenticationException e) {
            Map<String, Object> err = new HashMap<>();
            err.put("error", "Authentication failed");
            err.put("message", e.getMessage());
            err.put("status", 401);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(err);
        }
    }

    @GetMapping("/test")
    public ResponseEntity<?> testEndpoint() {
        return ResponseEntity.ok(Map.of(
                "message", "Public endpoint - no authentication required",
                "timestamp", java.time.LocalDateTime.now().toString()));
    }

    @GetMapping("/api/test-protected")
    public ResponseEntity<?> testProtected() {
        return ResponseEntity.ok(Map.of(
                "message", "Protected endpoint - you are authenticated",
                "timestamp", java.time.LocalDateTime.now().toString()));
    }
}
