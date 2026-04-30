package com.example.groupassignment2.model;

public abstract class User {
    private final String userId;
    private final String fullName;

    protected User(String userId, String fullName) {
        this.userId = userId;
        this.fullName = fullName;
    }

    public String getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public abstract String accessSystem();
}
