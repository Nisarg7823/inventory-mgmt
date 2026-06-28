package com.inventory.order.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApiError {
    private int status;
    private String error;
    private String message;
    private String timestamp;
    private String path;

    public ApiError(int status, String error, String message, String timestamp, String path) {
        this.status = status;
        this.error = error;
        this.message = message;
        this.timestamp = timestamp;
        this.path = path;
    }
}