package com.inventory.order.dto;

import com.inventory.order.controller.AdminController;

public class BulkCreateUsersRequest {
    private java.util.List<CreateUserRequest> users;

    public java.util.List<CreateUserRequest> getUsers() { return users; }
    public void setUsers(java.util.List<CreateUserRequest> users) { this.users = users; }
}