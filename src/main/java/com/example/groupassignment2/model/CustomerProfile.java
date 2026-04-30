package com.example.groupassignment2.model;

import java.util.List;

public class CustomerProfile extends AccessProfile {
    public CustomerProfile() {
        super("Customer", "CUS");
    }

    @Override
    public String describeResponsibilities() {
        return "Tracks owner queries, contact details, and vehicle condition follow-ups.";
    }

    @Override
    public List<String> allowedModules() {
        return List.of("customer");
    }
}
