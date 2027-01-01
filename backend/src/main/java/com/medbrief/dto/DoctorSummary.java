package com.medbrief.dto;

import java.time.LocalDate;
import java.util.List;

public class DoctorSummary {

    private String patientName;
    private String relation;
    private String familyName;
    private String scope; // "Self" or "All Members"
    private LocalDate generatedDate;
    private List<DoctorLab> labs = new java.util.ArrayList<>();
    private List<DoctorMedicine> medicines = new java.util.ArrayList<>();
    private List<DoctorFollowUp> followUps = new java.util.ArrayList<>();
    private long reportCount;

    public DoctorSummary() {
    }

    public DoctorSummary(String patientName, String relation, String familyName, String scope,
                         LocalDate generatedDate, List<DoctorLab> labs, List<DoctorMedicine> medicines,
                         List<DoctorFollowUp> followUps, long reportCount) {
        this.patientName = patientName;
        this.relation = relation;
        this.familyName = familyName;
        this.scope = scope;
        this.generatedDate = generatedDate;
        this.labs = labs;
        this.medicines = medicines;
        this.followUps = followUps;
        this.reportCount = reportCount;
    }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    public String getRelation() { return relation; }
    public void setRelation(String relation) { this.relation = relation; }
    public String getFamilyName() { return familyName; }
    public void setFamilyName(String familyName) { this.familyName = familyName; }
    public String getScope() { return scope; }
    public void setScope(String scope) { this.scope = scope; }
    public LocalDate getGeneratedDate() { return generatedDate; }
    public void setGeneratedDate(LocalDate generatedDate) { this.generatedDate = generatedDate; }
    public List<DoctorLab> getLabs() { return labs; }
    public void setLabs(List<DoctorLab> labs) { this.labs = labs; }
    public List<DoctorMedicine> getMedicines() { return medicines; }
    public void setMedicines(List<DoctorMedicine> medicines) { this.medicines = medicines; }
    public List<DoctorFollowUp> getFollowUps() { return followUps; }
    public void setFollowUps(List<DoctorFollowUp> followUps) { this.followUps = followUps; }
    public long getReportCount() { return reportCount; }
    public void setReportCount(long reportCount) { this.reportCount = reportCount; }

    public static class DoctorLab {
        private String testName;
        private String latestValue;
        private String unit;
        private String referenceMin;
        private String referenceMax;
        private String riskStatus;
        private String riskReason;
        private LocalDate testDate;
        private boolean outOfRange;

        public DoctorLab() {
        }

        public DoctorLab(String testName, String latestValue, String unit, String referenceMin,
                         String referenceMax, String riskStatus, String riskReason,
                         LocalDate testDate, boolean outOfRange) {
            this.testName = testName;
            this.latestValue = latestValue;
            this.unit = unit;
            this.referenceMin = referenceMin;
            this.referenceMax = referenceMax;
            this.riskStatus = riskStatus;
            this.riskReason = riskReason;
            this.testDate = testDate;
            this.outOfRange = outOfRange;
        }

        public String getTestName() { return testName; }
        public void setTestName(String testName) { this.testName = testName; }
        public String getLatestValue() { return latestValue; }
        public void setLatestValue(String latestValue) { this.latestValue = latestValue; }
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
        public boolean isOutOfRange() { return outOfRange; }
        public void setOutOfRange(boolean outOfRange) { this.outOfRange = outOfRange; }
    }

    public static class DoctorMedicine {
        private String name;
        private String dosage;
        private String reminderTimes;
        private LocalDate startDate;
        private LocalDate endDate;
        private boolean active;
        private Long familyMemberId;

        public DoctorMedicine() {
        }

        public DoctorMedicine(String name, String dosage, String reminderTimes, LocalDate startDate,
                             LocalDate endDate, boolean active, Long familyMemberId) {
            this.name = name;
            this.dosage = dosage;
            this.reminderTimes = reminderTimes;
            this.startDate = startDate;
            this.endDate = endDate;
            this.active = active;
            this.familyMemberId = familyMemberId;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDosage() { return dosage; }
        public void setDosage(String dosage) { this.dosage = dosage; }
        public String getReminderTimes() { return reminderTimes; }
        public void setReminderTimes(String reminderTimes) { this.reminderTimes = reminderTimes; }
        public LocalDate getStartDate() { return startDate; }
        public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
        public LocalDate getEndDate() { return endDate; }
        public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
        public boolean isActive() { return active; }
        public void setActive(boolean active) { this.active = active; }
        public Long getFamilyMemberId() { return familyMemberId; }
        public void setFamilyMemberId(Long familyMemberId) { this.familyMemberId = familyMemberId; }
    }

    public static class DoctorFollowUp {
        private String title;
        private String description;
        private String type;
        private LocalDate dueDate;
        private String status;
        private Long familyMemberId;

        public DoctorFollowUp() {
        }

        public DoctorFollowUp(String title, String description, String type, LocalDate dueDate,
                              String status, Long familyMemberId) {
            this.title = title;
            this.description = description;
            this.type = type;
            this.dueDate = dueDate;
            this.status = status;
            this.familyMemberId = familyMemberId;
        }

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public LocalDate getDueDate() { return dueDate; }
        public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public Long getFamilyMemberId() { return familyMemberId; }
        public void setFamilyMemberId(Long familyMemberId) { this.familyMemberId = familyMemberId; }
    }
}