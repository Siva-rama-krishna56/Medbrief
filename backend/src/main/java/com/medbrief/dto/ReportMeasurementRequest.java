package com.medbrief.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class ReportMeasurementRequest {

    private Long reportId;

    @NotBlank(message = "Test name is required")
    private String testName;

    @NotBlank(message = "Value is required")
    private String value;

    private String unit;

    private String referenceMin;

    private String referenceMax;

    @NotNull(message = "Test date is required")
    private LocalDate testDate;

    public Long getReportId() { return reportId; }
    public void setReportId(Long reportId) { this.reportId = reportId; }
    public String getTestName() { return testName; }
    public void setTestName(String testName) { this.testName = testName; }
    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public String getReferenceMin() { return referenceMin; }
    public void setReferenceMin(String referenceMin) { this.referenceMin = referenceMin; }
    public String getReferenceMax() { return referenceMax; }
    public void setReferenceMax(String referenceMax) { this.referenceMax = referenceMax; }
    public LocalDate getTestDate() { return testDate; }
    public void setTestDate(LocalDate testDate) { this.testDate = testDate; }
}