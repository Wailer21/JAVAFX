package com.example.groupassignment2.model;

public class AdminUser extends User {
    public AdminUser(String userId, String fullName) {
        super(userId, fullName);
    }

    @Override
    public String accessSystem() {
        return "Admin access: manage users, roles, and permissions.";
    }
}
