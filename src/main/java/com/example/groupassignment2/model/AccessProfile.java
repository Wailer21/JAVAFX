package com.example.groupassignment2.model;

import java.util.List;

public abstract class AccessProfile {
    private final String profileName;
    private final String userIdPrefix;

    protected AccessProfile(String profileName, String userIdPrefix) {
        this.profileName = profileName;
        this.userIdPrefix = userIdPrefix;
    }

    public String getProfileName() {
        return profileName;
    }

    public String getUserIdPrefix() {
        return userIdPrefix;
    }

    public abstract String describeResponsibilities();

    public abstract List<String> allowedModules();

    public boolean canAccess(String moduleKey) {
        return allowedModules().contains(moduleKey);
    }
}
