package com.example.groupassignment2.model;

public class AdminAccessRecord {
    private final int accessId;
    private final String userId;
    private final String roleCode;
    private final String userName;
    private final String loginUsername;
    private final String loginPassword;
    private final String organization;
    private final String accessLevel;
    private final String accessStatus;

    public AdminAccessRecord(
            int accessId,
            String userId,
            String roleCode,
            String userName,
            String loginUsername,
            String loginPassword,
            String organization,
            String accessLevel,
            String accessStatus
    ) {
        this.accessId = accessId;
        this.userId = userId;
        this.roleCode = roleCode;
        this.userName = userName;
        this.loginUsername = loginUsername;
        this.loginPassword = loginPassword;
        this.organization = organization;
        this.accessLevel = accessLevel;
        this.accessStatus = accessStatus;
    }

    public int getAccessId() {
        return accessId;
    }

    public String getUserId() {
        return userId;
    }

    public String getRoleCode() {
        return roleCode;
    }

    public String getUserName() {
        return userName;
    }

    public String getLoginUsername() {
        return loginUsername;
    }

    public String getLoginPassword() {
        return loginPassword;
    }

    public String getOrganization() {
        return organization;
    }

    public String getAccessLevel() {
        return accessLevel;
    }

    public String getAccessStatus() {
        return accessStatus;
    }

    public boolean isActive() {
        return "Active".equalsIgnoreCase(accessStatus);
    }
}
