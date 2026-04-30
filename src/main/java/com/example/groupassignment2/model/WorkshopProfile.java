package com.example.groupassignment2.model;

import java.util.List;

public class WorkshopProfile extends AccessProfile {
    public WorkshopProfile() {
        super("Workshop", "WRK");
    }

    @Override
    public String describeResponsibilities() {
        return "Maintains registration and vehicle service history for technical inspections.";
    }

    @Override
    public List<String> allowedModules() {
        return List.of("workshop");
    }
}
