package com.example.groupassignment2.model;

import java.time.LocalDate;

public class CustomerQuery {
    private final int queryId;
    private final int customerId;
    private final int vehicleId;
    private final LocalDate queryDate;
    private final String queryText;
    private final String responseText;
    private final String status;

    public CustomerQuery(int queryId, int customerId, int vehicleId, LocalDate queryDate, String queryText, String responseText) {
        this(queryId, customerId, vehicleId, queryDate, queryText, responseText,
                responseText == null || responseText.isBlank() ? "Pending" : "Answered");
    }

    public CustomerQuery(int queryId, int customerId, int vehicleId, LocalDate queryDate, String queryText, String responseText, String status) {
        this.queryId = queryId;
        this.customerId = customerId;
        this.vehicleId = vehicleId;
        this.queryDate = queryDate;
        this.queryText = queryText;
        this.responseText = responseText;
        this.status = status;
    }

    public int getQueryId() {
        return queryId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public LocalDate getQueryDate() {
        return queryDate;
    }

    public String getQueryText() {
        return queryText;
    }

    public String getResponseText() {
        return responseText;
    }

    public String getStatus() {
        return status;
    }
}
