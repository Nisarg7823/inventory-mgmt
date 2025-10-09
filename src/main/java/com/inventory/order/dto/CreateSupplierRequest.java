package com.inventory.order.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class CreateSupplierRequest {
    private String name;
    private String contactPerson;
    private String email;
    private String phone;
    private String address;
    private String status;
    private Double rating;
} 