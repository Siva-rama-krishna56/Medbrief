package com.medbrief.dto;

import java.time.LocalDate;

public class MeasurementTrendEntry {

    private LocalDate testDate;
    private String value;
    private String unit;
    private String status;

    public MeasurementTrendEntry() {
    }

    public MeasurementTrendEntry(LocalDate testDate, String value, String unit, String status) {
        this.testDate = testDate;
        this.value = value;
        this.unit = unit;
        this.status = status;
    }

    public LocalDate getTestDate() { return testDate; }
    public void setTestDate(LocalDate testDate) { this.testDate = testDate; }
    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}