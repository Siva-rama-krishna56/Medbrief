package com.medbrief.dto;

import java.time.LocalDate;

public class RiskAlert {

    private Long id;
    private Long reportId;
    private Long familyMemberId;
    private String familyMemberName;
    private String testName;
    private String value;
    private String unit;
    private String referenceMin;
    private String referenceMax;
    private String riskStatus;
    private String riskReason;
    private LocalDate testDate;
    private String reportFilename;

    public RiskAlert() {
    }

    public RiskAlert(Long id, Long reportId, Long familyMemberId, String familyMemberName,
                     String testName, String value, String unit, String referenceMin,
                     String referenceMax, String riskStatus, String riskReason,
                     LocalDate testDate, String reportFilename) {
        this.id = id;
        this.reportId = reportId;
        this.familyMemberId = familyMemberId;
        this.familyMemberName = familyMemberName;
        this.testName = testName;
        this.value = value;
        this.unit = unit;
        this.referenceMin = referenceMin;
        this.referenceMax = referenceMax;
        this.riskStatus = riskStatus;
        this.riskReason = riskReason;
        this.testDate = testDate;
        this.reportFilename = reportFilename;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getReportId() { return reportId; }
    public void setReportId(Long reportId) { this.reportId = reportId; }
    public Long getFamilyMemberId() { return familyMemberId; }
    public void setFamilyMemberId(Long familyMemberId) { this.familyMemberId = familyMemberId; }
    public String getFamilyMemberName() { return familyMemberName; }
    public void setFamilyMemberName(String familyMemberName) { this.familyMemberName = familyMemberName; }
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
    public String getRiskStatus() { return riskStatus; }
    public void setRiskStatus(String riskStatus) { this.riskStatus = riskStatus; }
    public String getRiskReason() { return riskReason; }
    public void setRiskReason(String riskReason) { this.riskReason = riskReason; }
    public LocalDate getTestDate() { return testDate; }
    public void setTestDate(LocalDate testDate) { this.testDate = testDate; }
    public String getReportFilename() { return reportFilename; }
    public void setReportFilename(String reportFilename) { this.reportFilename = reportFilename; }
}