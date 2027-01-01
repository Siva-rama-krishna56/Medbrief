package com.medbrief.dto;

import java.time.LocalDate;

public class ExplanationItem {

    private String testName;
    private String displayName;
    private String value;
    private String unit;
    private String referenceMin;
    private String referenceMax;
    private LocalDate testDate;
    private String riskStatus;
    private String riskReason;
    private String whatItMeasures;
    private String normalRangeHint;
    private String plainEnglishInterpretation;
    private String nextStep;

    public ExplanationItem() {
    }

    public ExplanationItem(String testName, String displayName, String value, String unit,
                           String referenceMin, String referenceMax, LocalDate testDate,
                           String riskStatus, String riskReason, String whatItMeasures,
                           String normalRangeHint, String plainEnglishInterpretation, String nextStep) {
        this.testName = testName;
        this.displayName = displayName;
        this.value = value;
        this.unit = unit;
        this.referenceMin = referenceMin;
        this.referenceMax = referenceMax;
        this.testDate = testDate;
        this.riskStatus = riskStatus;
        this.riskReason = riskReason;
        this.whatItMeasures = whatItMeasures;
        this.normalRangeHint = normalRangeHint;
        this.plainEnglishInterpretation = plainEnglishInterpretation;
        this.nextStep = nextStep;
    }

    public String getTestName() { return testName; }
    public void setTestName(String testName) { this.testName = testName; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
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
    public String getRiskStatus() { return riskStatus; }
    public void setRiskStatus(String riskStatus) { this.riskStatus = riskStatus; }
    public String getRiskReason() { return riskReason; }
    public void setRiskReason(String riskReason) { this.riskReason = riskReason; }
    public String getWhatItMeasures() { return whatItMeasures; }
    public void setWhatItMeasures(String whatItMeasures) { this.whatItMeasures = whatItMeasures; }
    public String getNormalRangeHint() { return normalRangeHint; }
    public void setNormalRangeHint(String normalRangeHint) { this.normalRangeHint = normalRangeHint; }
    public String getPlainEnglishInterpretation() { return plainEnglishInterpretation; }
    public void setPlainEnglishInterpretation(String plainEnglishInterpretation) { this.plainEnglishInterpretation = plainEnglishInterpretation; }
    public String getNextStep() { return nextStep; }
    public void setNextStep(String nextStep) { this.nextStep = nextStep; }
}