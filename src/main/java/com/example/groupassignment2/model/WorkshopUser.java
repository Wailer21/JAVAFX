package com.example.groupassignment2.model;

public class WorkshopUser extends User {
    public WorkshopUser(String userId, String fullName) {
        super(userId, fullName);
    }

    @Override
    public String accessSystem() {
        return "Workshop access: register vehicles and maintain service history.";
    }
}
