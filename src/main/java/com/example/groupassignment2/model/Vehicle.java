package com.example.groupassignment2.model;

public class Vehicle {
    private final int vehicleId;
    private final String registrationNumber;
    private final String make;
    private final String model;
    private final int year;
    private final int ownerId;

    public Vehicle(int vehicleId, String registrationNumber, String make, String model, int year, int ownerId) {
        this.vehicleId = vehicleId;
        this.registrationNumber = registrationNumber;
        this.make = make;
        this.model = model;
        this.year = year;
        this.ownerId = ownerId;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public String getMake() {
        return make;
    }

    public String getModel() {
        return model;
    }

    public int getYear() {
        return year;
    }

    public int getOwnerId() {
        return ownerId;
    }

    public String getDisplayName() {
        return year + " " + make + " " + model;
    }
}
