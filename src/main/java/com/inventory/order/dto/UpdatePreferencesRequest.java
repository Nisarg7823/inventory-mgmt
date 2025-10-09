package com.inventory.order.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class UpdatePreferencesRequest {
    private Boolean newsletter;
    private Boolean marketing;
    private String language;
    private String timezone;
    private String currency;
} 