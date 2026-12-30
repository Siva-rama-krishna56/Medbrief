package com.medbrief.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class DoctorVisitSummaryResponse {

    private Long id;
    private Long reportId;
    private LocalDate visitDate;
    private String doctorName;
    private String purpose;
    private String findings;
    private String recommendations;
    private LocalDate nextVisitDate;
    private String summaryText;
    private LocalDateTime createdAt;

    public DoctorVisitSummaryResponse() {
    }

    public DoctorVisitSummaryResponse(Long id, Long reportId, LocalDate visitDate, String doctorName,
                                      String purpose, String findings, String recommendations,
                                      LocalDate nextVisitDate, String summaryText, LocalDateTime createdAt) {
        this.id = id;
        this.reportId = reportId;
        this.visitDate = visitDate;
        this.doctorName = doctorName;
        this.purpose = purpose;
        this.findings = findings;
        this.recommendations = recommendations;
        this.nextVisitDate = nextVisitDate;
        this.summaryText = summaryText;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getReportId() { return reportId; }
    public void setReportId(Long reportId) { this.reportId = reportId; }
    public LocalDate getVisitDate() { return visitDate; }
    public void setVisitDate(LocalDate visitDate) { this.visitDate = visitDate; }
    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
    public String getFindings() { return findings; }
    public void setFindings(String findings) { this.findings = findings; }
    public String getRecommendations() { return recommendations; }
    public void setRecommendations(String recommendations) { this.recommendations = recommendations; }
    public LocalDate getNextVisitDate() { return nextVisitDate; }
    public void setNextVisitDate(LocalDate nextVisitDate) { this.nextVisitDate = nextVisitDate; }
    public String getSummaryText() { return summaryText; }
    public void setSummaryText(String summaryText) { this.summaryText = summaryText; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}