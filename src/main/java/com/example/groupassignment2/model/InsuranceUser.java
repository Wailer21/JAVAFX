package com.example.groupassignment2.model;

public class InsuranceUser extends User {
    public InsuranceUser(String userId, String fullName) {
        super(userId, fullName);
    }

    @Override
    public String accessSystem() {
        return "Insurance access: manage policies, renewals, and insurance status.";
    }
}
