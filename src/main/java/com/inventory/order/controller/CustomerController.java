package com.inventory.order.controller;

import com.inventory.order.model.Customer;
import com.inventory.order.repository.CustomerRepository;
import com.inventory.order.dto.CreateCustomerRequest;
import com.inventory.order.dto.UpdateCustomerRequest;
import com.inventory.order.dto.UpdatePreferencesRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/customers")
@PreAuthorize("hasRole('ADMIN')")
public class CustomerController {

    @Autowired
    private CustomerRepository customerRepository;

    // GET /customers → List all customers
    @GetMapping
    public ResponseEntity<?> getAllCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(required = false) String search) {
        
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Customer> customerPage;
            
            if (search != null && !search.trim().isEmpty()) {
                customerPage = customerRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                    search, search, search, pageable);
            } else {
                customerPage = customerRepository.findAll(pageable);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("customers", customerPage.getContent());
            response.put("pagination", Map.of(
                "page", page,
                "size", size,
                "total", customerPage.getTotalElements(),
                "totalPages", customerPage.getTotalPages()
            ));
            response.put("generatedAt", LocalDateTime.now());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to fetch customers");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // GET /customers/{id} → Get customer by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getCustomerById(@PathVariable UUID id) {
        try {
            Optional<Customer> customer = customerRepository.findById(id);
            if (customer.isEmpty()) {
                return ResponseEntity.status(404).body(Map.of("error", "Customer not found"));
            }
            
            return ResponseEntity.ok(customer.get());
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to fetch customer");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // POST /customers → Create new customer
    @PostMapping
    public ResponseEntity<?> createCustomer(@RequestBody CreateCustomerRequest request) {
        try {
            // Validate required fields
            if (request.getFirstName() == null || request.getFirstName().trim().isEmpty()) {
                return ResponseEntity.status(400).body(Map.of("error", "First name is required"));
            }
            
            if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
                return ResponseEntity.status(400).body(Map.of("error", "Email is required"));
            }
            
            // Check if email already exists
            if (customerRepository.existsByEmail(request.getEmail())) {
                return ResponseEntity.status(409).body(Map.of("error", "Email already exists"));
            }
            
            Customer customer = Customer.builder()
                    .firstName(request.getFirstName())
                    .lastName(request.getLastName())
                    .email(request.getEmail())
                    .phone(request.getPhone())
                    .address(request.getAddress())
                    .status(request.getStatus() != null ? request.getStatus() : "ACTIVE")
                    .customerType(request.getCustomerType() != null ? request.getCustomerType() : "REGULAR")
                    .totalOrders(0)
                    .totalSpent(0.0)
                    .build();
            
            Customer savedCustomer = customerRepository.save(customer);
            return ResponseEntity.ok(savedCustomer);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to create customer");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // PUT /customers/{id} → Update customer
    @PutMapping("/{id}")
    public ResponseEntity<?> updateCustomer(@PathVariable UUID id, @RequestBody UpdateCustomerRequest request) {
        try {
            Optional<Customer> existingCustomer = customerRepository.findById(id);
            if (existingCustomer.isEmpty()) {
                return ResponseEntity.status(404).body(Map.of("error", "Customer not found"));
            }
            
            Customer customer = existingCustomer.get();
            
            if (request.getFirstName() != null) customer.setFirstName(request.getFirstName());
            if (request.getLastName() != null) customer.setLastName(request.getLastName());
            if (request.getEmail() != null) customer.setEmail(request.getEmail());
            if (request.getPhone() != null) customer.setPhone(request.getPhone());
            if (request.getAddress() != null) customer.setAddress(request.getAddress());
            if (request.getStatus() != null) customer.setStatus(request.getStatus());
            if (request.getCustomerType() != null) customer.setCustomerType(request.getCustomerType());
            
            Customer updatedCustomer = customerRepository.save(customer);
            return ResponseEntity.ok(updatedCustomer);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to update customer");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // DELETE /customers/{id} → Delete customer
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCustomer(@PathVariable UUID id) {
        try {
            if (!customerRepository.existsById(id)) {
                return ResponseEntity.status(404).body(Map.of("error", "Customer not found"));
            }
            
            customerRepository.deleteById(id);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Customer deleted successfully");
            response.put("customerId", id);
            response.put("deletedAt", LocalDateTime.now());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to delete customer");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // GET /customers/{id}/orders → Get customer orders
    @GetMapping("/{id}/orders")
    public ResponseEntity<?> getCustomerOrders(@PathVariable UUID id) {
        try {
            // Mock data - in real system, fetch from database
            List<Map<String, Object>> orders = List.of(
                Map.of(
                    "id", UUID.randomUUID(),
                    "orderNumber", "ORD-001",
                    "orderDate", LocalDateTime.now().minusDays(10),
                    "status", "DELIVERED",
                    "totalAmount", 150.00,
                    "items", List.of("Laptop", "Mouse")
                ),
                Map.of(
                    "id", UUID.randomUUID(),
                    "orderNumber", "ORD-002",
                    "orderDate", LocalDateTime.now().minusDays(5),
                    "status", "IN_TRANSIT",
                    "totalAmount", 75.00,
                    "items", List.of("Keyboard")
                )
            );
            
            Map<String, Object> response = new HashMap<>();
            response.put("customerId", id);
            response.put("orders", orders);
            response.put("totalOrders", orders.size());
            response.put("generatedAt", LocalDateTime.now());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to fetch customer orders");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // GET /customers/{id}/preferences → Get customer preferences
    @GetMapping("/{id}/preferences")
    public ResponseEntity<?> getCustomerPreferences(@PathVariable UUID id) {
        try {
            // Mock data - in real system, fetch from database
            Map<String, Object> preferences = Map.of(
                "customerId", id,
                "newsletter", true,
                "marketing", false,
                "language", "English",
                "timezone", "UTC-5",
                "currency", "USD",
                "updatedAt", LocalDateTime.now()
            );
            
            return ResponseEntity.ok(preferences);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to fetch customer preferences");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // PUT /customers/{id}/preferences → Update customer preferences
    @PutMapping("/{id}/preferences")
    public ResponseEntity<?> updateCustomerPreferences(@PathVariable UUID id, @RequestBody UpdatePreferencesRequest request) {
        try {
            // In a real system, update preferences in database
            Map<String, Object> preferences = Map.of(
                "customerId", id,
                "newsletter", request.getNewsletter() != null ? request.getNewsletter() : true,
                "marketing", request.getMarketing() != null ? request.getMarketing() : false,
                "language", request.getLanguage() != null ? request.getLanguage() : "English",
                "timezone", request.getTimezone() != null ? request.getTimezone() : "UTC-5",
                "currency", request.getCurrency() != null ? request.getCurrency() : "USD",
                "updatedAt", LocalDateTime.now(),
                "message", "Preferences updated successfully"
            );
            
            return ResponseEntity.ok(preferences);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to update customer preferences");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // GET /customers/stats → Get customer statistics
    @GetMapping("/stats")
    public ResponseEntity<?> getCustomerStats() {
        try {
            // Mock data - in real system, calculate from database
            Map<String, Object> stats = Map.of(
                "totalCustomers", 1250,
                "activeCustomers", 1180,
                "inactiveCustomers", 70,
                "newCustomersThisMonth", 45,
                "premiumCustomers", 180,
                "averageOrderValue", 125.50,
                "totalRevenue", 156875.00,
                "generatedAt", LocalDateTime.now()
            );
            
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to fetch customer statistics");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }


}




