package com.inventory.order.controller;

import com.inventory.order.model.Order;
import com.inventory.order.model.Product;
import com.inventory.order.model.Payment;
import com.inventory.order.repository.OrderRepository;
import com.inventory.order.repository.ProductRepository;
import com.inventory.order.repository.PaymentRepository;
import com.inventory.order.dto.ExportReportRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.format.annotation.DateTimeFormat;

@RestController
@RequestMapping("/api/reports")
@PreAuthorize("hasRole('ADMIN')")
public class ReportController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    // GET /reports/sales → Sales report with date range
    @GetMapping("/sales")
    public ResponseEntity<?> generateSalesReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "json") String format) {

        try {
            LocalDateTime start = startDate != null ? startDate.atStartOfDay() : LocalDate.now().minusDays(30).atStartOfDay();
            LocalDateTime end = endDate != null ? endDate.atTime(LocalTime.MAX) : LocalDateTime.now();

            List<Order> orders = orderRepository.findByCreatedAtBetween(start, end);

            // Calculate sales metrics
            Double totalRevenue = orders.stream()
                    .map(Order::getTotalAmount)
                    .filter(amount -> amount != null)
                    .reduce(0.0, Double::sum);

            long totalOrders = orders.size();
            Double averageOrderValue = totalOrders > 0 ?
                    totalRevenue / totalOrders :
                    0.0;

            // Sales by status
            Map<String, Long> salesByStatus = orders.stream()
                    .collect(Collectors.groupingBy(
                            order -> order.getStatus() != null ? order.getStatus() : "UNKNOWN",
                            Collectors.counting()
                    ));

            // Sales by date
            Map<String, Long> salesByDate = orders.stream()
                    .collect(Collectors.groupingBy(
                            order -> order.getCreatedAt().toLocalDate().toString(),
                            Collectors.counting()
                    ));

            Map<String, Object> report = new HashMap<>();
            report.put("reportType", "SALES_REPORT");
            report.put("period", Map.of("start", start, "end", end));
            report.put("summary", Map.of(
                "totalOrders", totalOrders,
                "totalRevenue", totalRevenue,
                "averageOrderValue", averageOrderValue
            ));
            report.put("salesByStatus", salesByStatus);
            report.put("salesByDate", salesByDate);
            report.put("format", format);
            report.put("generatedAt", LocalDateTime.now());

            return ResponseEntity.ok(report);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to generate sales report");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // GET /reports/inventory → Inventory report
    @GetMapping("/inventory")
    public ResponseEntity<?> generateInventoryReport(
            @RequestParam(defaultValue = "json") String format) {

        try {
            List<Product> products = productRepository.findAll();

            // Inventory summary
            long totalProducts = products.size();
            long outOfStock = products.stream()
                    .filter(p -> p.getStockQuantity() != null && p.getStockQuantity() == 0)
                    .count();

            long lowStock = products.stream()
                    .filter(p -> p.getReorderLevel() != null && p.getStockQuantity() != null &&
                               p.getStockQuantity() <= p.getReorderLevel() && p.getStockQuantity() > 0)
                    .count();

            // Stock value
            Double totalStockValue = products.stream()
                    .map(p -> {
                        Double price = p.getPrice() != null ? p.getPrice() : 0.0;
                        Integer quantity = p.getStockQuantity() != null ? p.getStockQuantity() : 0;
                        return price * quantity;
                    })
                    .reduce(0.0, Double::sum);

            // Products by warehouse location
            Map<String, Long> productsByLocation = products.stream()
                    .collect(Collectors.groupingBy(
                            p -> p.getWarehouseLocation() != null ? p.getWarehouseLocation() : "UNKNOWN",
                            Collectors.counting()
                    ));

            Map<String, Object> report = new HashMap<>();
            report.put("reportType", "INVENTORY_REPORT");
            report.put("summary", Map.of(
                "totalProducts", totalProducts,
                "outOfStock", outOfStock,
                "lowStock", lowStock,
                "totalStockValue", totalStockValue
            ));
            report.put("productsByLocation", productsByLocation);
            report.put("format", format);
            report.put("generatedAt", LocalDateTime.now());

            return ResponseEntity.ok(report);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to generate inventory report");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // GET /reports/payments → Payment report
    @GetMapping("/payments")
    public ResponseEntity<?> generatePaymentReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "json") String format) {

        try {
            LocalDateTime start = startDate != null ? startDate.atStartOfDay() : LocalDate.now().minusDays(30).atStartOfDay();
            LocalDateTime end = endDate != null ? endDate.atTime(LocalTime.MAX) : LocalDateTime.now();

            List<Payment> payments = paymentRepository.findByCreatedAtBetween(start, end);

            // Payment summary
            BigDecimal totalAmount = payments.stream()
                    .map(Payment::getAmount)
                    .filter(amount -> amount != null)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            long totalPayments = payments.size();

            // Payments by status
            Map<String, Long> paymentsByStatus = payments.stream()
                    .collect(Collectors.groupingBy(
                            payment -> payment.getStatus() != null ? payment.getStatus() : "UNKNOWN",
                            Collectors.counting()
                    ));

            // Payments by method
            Map<String, Long> paymentsByMethod = payments.stream()
                    .collect(Collectors.groupingBy(
                            payment -> payment.getPaymentMethod() != null ? payment.getPaymentMethod() : "UNKNOWN",
                            Collectors.counting()
                    ));

            Map<String, Object> report = new HashMap<>();
            report.put("reportType", "PAYMENT_REPORT");
            report.put("period", Map.of("start", start, "end", end));
            report.put("summary", Map.of(
                "totalPayments", totalPayments,
                "totalAmount", totalAmount
            ));
            report.put("paymentsByStatus", paymentsByStatus);
            report.put("paymentsByMethod", paymentsByMethod);
            report.put("format", format);
            report.put("generatedAt", LocalDateTime.now());

            return ResponseEntity.ok(report);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to generate payment report");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // GET /reports/orders → Order report
    @GetMapping("/orders")
    public ResponseEntity<?> generateOrderReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "json") String format) {

        try {
            LocalDateTime start = startDate != null ? startDate.atStartOfDay() : LocalDate.now().minusDays(30).atStartOfDay();
            LocalDateTime end = endDate != null ? endDate.atTime(LocalTime.MAX) : LocalDateTime.now();

            List<Order> orders = orderRepository.findByCreatedAtBetween(start, end);

            // Order summary
            long totalOrders = orders.size();
            Double totalRevenue = orders.stream()
                    .map(Order::getTotalAmount)
                    .filter(amount -> amount != null)
                    .reduce(0.0, Double::sum);

            // Orders by status
            Map<String, Long> ordersByStatus = orders.stream()
                    .collect(Collectors.groupingBy(
                            order -> order.getStatus() != null ? order.getStatus() : "UNKNOWN",
                            Collectors.counting()
                    ));

            // Orders by date
            Map<String, Long> ordersByDate = orders.stream()
                    .collect(Collectors.groupingBy(
                            order -> order.getCreatedAt().toLocalDate().toString(),
                            Collectors.counting()
                    ));

            Map<String, Object> report = new HashMap<>();
            report.put("reportType", "ORDER_REPORT");
            report.put("period", Map.of("start", start, "end", end));
            report.put("summary", Map.of(
                "totalOrders", totalOrders,
                "totalRevenue", totalRevenue
            ));
            report.put("ordersByStatus", ordersByStatus);
            report.put("ordersByDate", ordersByDate);
            report.put("format", format);
            report.put("generatedAt", LocalDateTime.now());

            return ResponseEntity.ok(report);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to generate order report");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // POST /reports/export → Export report in specific format
    @PostMapping("/export")
    public ResponseEntity<?> exportReport(@RequestBody ExportReportRequest request) {
        try {
            // In a real system, this would generate and return the file
            // For now, we'll return a success message with the report data

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Report exported successfully");
            response.put("reportType", request.getReportType());
            response.put("format", request.getFormat());
            response.put("period", request.getPeriod());
            response.put("exportedAt", LocalDateTime.now());
            response.put("downloadUrl", "/api/reports/download/" + System.currentTimeMillis());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to export report");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // GET /reports/summary → Overall system summary
    @GetMapping("/summary")
    public ResponseEntity<?> getSystemSummary() {
        try {
            // Get current date for calculations
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime startOfMonth = LocalDate.now().withDayOfMonth(1).atStartOfDay();
            LocalDateTime startOfWeek = LocalDate.now().minusDays(7).atStartOfDay();

            // Monthly metrics
            List<Order> monthlyOrders = orderRepository.findByCreatedAtBetween(startOfMonth, now);
            Double monthlyRevenue = monthlyOrders.stream()
                    .map(Order::getTotalAmount)
                    .filter(amount -> amount != null)
                    .reduce(0.0, Double::sum);

            // Weekly metrics
            List<Order> weeklyOrders = orderRepository.findByCreatedAtBetween(startOfWeek, now);
            Double weeklyRevenue = weeklyOrders.stream()
                    .map(Order::getTotalAmount)
                    .filter(amount -> amount != null)
                    .reduce(0.0, Double::sum);

            // Overall metrics
            long totalProducts = productRepository.count();
            long totalOrders = orderRepository.count();

            Map<String, Object> summary = new HashMap<>();
            summary.put("currentPeriod", Map.of(
                "month", Map.of("orders", monthlyOrders.size(), "revenue", monthlyRevenue),
                "week", Map.of("orders", weeklyOrders.size(), "revenue", weeklyRevenue)
            ));
            summary.put("overall", Map.of(
                "totalProducts", totalProducts,
                "totalOrders", totalOrders
            ));
            summary.put("generatedAt", now);

            return ResponseEntity.ok(summary);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to generate system summary");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }
}



