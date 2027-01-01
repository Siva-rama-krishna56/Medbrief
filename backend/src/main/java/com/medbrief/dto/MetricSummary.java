package com.medbrief.dto;

import java.util.List;

public class MetricSummary {

    private String testName;
    private String category;
    private String unit;
    private String latestValue;
    private String referenceMin;
    private String referenceMax;
    private String riskStatus;
    private String riskReason;
    private String trend; // UP / DOWN / STABLE / UNKNOWN
    private String previousValue;
    private Long readingCount;

    private List<MeasurementTrendEntry> recent;

    public MetricSummary() {
    }

    public MetricSummary(String testName, String category, String unit, String latestValue,
                         String referenceMin, String referenceMax, String riskStatus, String riskReason,
                         String trend, String previousValue, Long readingCount, List<MeasurementTrendEntry> recent) {
        this.testName = testName;
        this.category = category;
        this.unit = unit;
        this.latestValue = latestValue;
        this.referenceMin = referenceMin;
        this.referenceMax = referenceMax;
        this.riskStatus = riskStatus;
        this.riskReason = riskReason;
        this.trend = trend;
        this.previousValue = previousValue;
        this.readingCount = readingCount;
        this.recent = recent;
    }

    public String getTestName() { return testName; }
    public void setTestName(String testName) { this.testName = testName; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public String getLatestValue() { return latestValue; }
    public void setLatestValue(String latestValue) { this.latestValue = latestValue; }
    public String getReferenceMin() { return referenceMin; }
    public void setReferenceMin(String referenceMin) { this.referenceMin = referenceMin; }
    public String getReferenceMax() { return referenceMax; }
    public void setReferenceMax(String referenceMax) { this.referenceMax = referenceMax; }
    public String getRiskStatus() { return riskStatus; }
    public void setRiskStatus(String riskStatus) { this.riskStatus = riskStatus; }
    public String getRiskReason() { return riskReason; }
    public void setRiskReason(String riskReason) { this.riskReason = riskReason; }
    public String getTrend() { return trend; }
    public void setTrend(String trend) { this.trend = trend; }
    public String getPreviousValue() { return previousValue; }
    public void setPreviousValue(String previousValue) { this.previousValue = previousValue; }
    public Long getReadingCount() { return readingCount; }
    public void setReadingCount(Long readingCount) { this.readingCount = readingCount; }
    public List<MeasurementTrendEntry> getRecent() { return recent; }
    public void setRecent(List<MeasurementTrendEntry> recent) { this.recent = recent; }
}