package com.example.groupassignment2.model;

public class CustomerUser extends User {
    public CustomerUser(String userId, String fullName) {
        super(userId, fullName);
    }

    @Override
    public String accessSystem() {
        return "Customer access: view owned vehicles and submit vehicle queries.";
    }
}
