package com.medbrief.dto;

import java.time.LocalDate;

public class MeasurementTrendEntry {

    private LocalDate testDate;
    private String value;
    private String unit;
    private String status;
    private String riskStatus;
    private String riskReason;

    public MeasurementTrendEntry() {
    }

    public MeasurementTrendEntry(LocalDate testDate, String value, String unit, String status, String riskStatus, String riskReason) {
        this.testDate = testDate;
        this.value = value;
        this.unit = unit;
        this.status = status;
        this.riskStatus = riskStatus;
        this.riskReason = riskReason;
    }

    public LocalDate getTestDate() { return testDate; }
    public void setTestDate(LocalDate testDate) { this.testDate = testDate; }
    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRiskStatus() { return riskStatus; }
    public void setRiskStatus(String riskStatus) { this.riskStatus = riskStatus; }
    public String getRiskReason() { return riskReason; }
    public void setRiskReason(String riskReason) { this.riskReason = riskReason; }
}