package com.medbrief.dto;

import java.time.LocalDate;

public class AlertResponse {

    private String type;
    private String severity;
    private String message;
    private String medicineName;
    private LocalDate date;

    public AlertResponse() {
    }

    public AlertResponse(String type, String severity, String message, String medicineName, LocalDate date) {
        this.type = type;
        this.severity = severity;
        this.message = message;
        this.medicineName = medicineName;
        this.date = date;
    }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getMedicineName() { return medicineName; }
    public void setMedicineName(String medicineName) { this.medicineName = medicineName; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
}