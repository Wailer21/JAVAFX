package com.example.groupassignment2.model;

import java.util.List;

public class AdminProfile extends AccessProfile {
    public AdminProfile() {
        super("Administrator", "ADM");
    }

    @Override
    public String describeResponsibilities() {
        return "Creates user IDs, grants or denies access, and oversees all modules.";
    }

    @Override
    public List<String> allowedModules() {
        return List.of("admin");
    }
}
