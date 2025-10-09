package com.inventory.order.dto;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateUserRequest {
    private String username;
    private String password;
    private String role;
    private String email;
    private String firstName;
    private String lastName;
    private String address;
}