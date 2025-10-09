package com.inventory.order.dto;

import lombok.Data;
import java.util.Map;

@Data
public class ExportReportRequest {
    private String reportType; // SALES, INVENTORY, PAYMENTS, ORDERS
    private String format; // CSV, EXCEL, PDF, JSON
    private Map<String, Object> period; // startDate, endDate
} 