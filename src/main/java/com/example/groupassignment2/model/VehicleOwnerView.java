package com.example.groupassignment2.model;

public class VehicleOwnerView {
    private final String registrationNumber;
    private final String vehicleName;
    private final String ownerName;
    private final String phone;
    private final String email;
    private final String insuranceStatus;

    public VehicleOwnerView(String registrationNumber, String vehicleName, String ownerName, String phone, String email, String insuranceStatus) {
        this.registrationNumber = registrationNumber;
        this.vehicleName = vehicleName;
        this.ownerName = ownerName;
        this.phone = phone;
        this.email = email;
        this.insuranceStatus = insuranceStatus;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public String getVehicleName() {
        return vehicleName;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getInsuranceStatus() {
        return insuranceStatus;
    }
}
