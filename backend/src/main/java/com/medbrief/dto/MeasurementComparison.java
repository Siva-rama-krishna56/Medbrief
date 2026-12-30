package com.medbrief.dto;

import java.util.List;

public class MeasurementComparison {

    private String testName;
    private String unit;
    private List<MeasurementTrendEntry> trend;

    public MeasurementComparison() {
    }

    public MeasurementComparison(String testName, String unit, List<MeasurementTrendEntry> trend) {
        this.testName = testName;
        this.unit = unit;
        this.trend = trend;
    }

    public String getTestName() { return testName; }
    public void setTestName(String testName) { this.testName = testName; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public List<MeasurementTrendEntry> getTrend() { return trend; }
    public void setTrend(List<MeasurementTrendEntry> trend) { this.trend = trend; }
}