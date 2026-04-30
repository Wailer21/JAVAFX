package com.example.groupassignment2.model;

import java.util.List;

public class PoliceProfile extends AccessProfile {
    public PoliceProfile() {
        super("Police", "POL");
    }

    @Override
    public String describeResponsibilities() {
        return "Reviews reports, violations, theft cases, and vehicle ownership validation.";
    }

    @Override
    public List<String> allowedModules() {
        return List.of("police");
    }
}
