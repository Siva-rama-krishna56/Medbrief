package com.medbrief.dto;

import java.time.LocalDate;

public class ReportMeasurementResponse {

    private Long id;
    private Long reportId;
    private String testName;
    private String value;
    private String unit;
    private String referenceMin;
    private String referenceMax;
    private LocalDate testDate;
    private String status;
    private String riskStatus;
    private String riskReason;

    public ReportMeasurementResponse() {
    }

    public ReportMeasurementResponse(Long id, Long reportId, String testName, String value,
                                     String unit, String referenceMin, String referenceMax,
                                     LocalDate testDate, String status, String riskStatus, String riskReason) {
        this.id = id;
        this.reportId = reportId;
        this.testName = testName;
        this.value = value;
        this.unit = unit;
        this.referenceMin = referenceMin;
        this.referenceMax = referenceMax;
        this.testDate = testDate;
        this.status = status;
        this.riskStatus = riskStatus;
        this.riskReason = riskReason;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRiskStatus() { return riskStatus; }
    public void setRiskStatus(String riskStatus) { this.riskStatus = riskStatus; }
    public String getRiskReason() { return riskReason; }
    public void setRiskReason(String riskReason) { this.riskReason = riskReason; }
}