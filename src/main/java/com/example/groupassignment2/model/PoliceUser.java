package com.example.groupassignment2.model;

public class PoliceUser extends User {
    public PoliceUser(String userId, String fullName) {
        super(userId, fullName);
    }

    @Override
    public String accessSystem() {
        return "Police access: verify vehicles, reports, violations, and risk status.";
    }
}
