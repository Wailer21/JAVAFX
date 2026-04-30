package com.example.groupassignment2.model;

import java.util.List;

public class InsuranceProfile extends AccessProfile {
    public InsuranceProfile() {
        super("Insurance", "INS");
    }

    @Override
    public String describeResponsibilities() {
        return "Verifies insured vehicles and tracks records needed for claims processing.";
    }

    @Override
    public List<String> allowedModules() {
        return List.of("insurance");
    }
}
