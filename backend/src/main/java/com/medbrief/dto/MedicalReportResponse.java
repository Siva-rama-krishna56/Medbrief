package com.medbrief.dto;

import java.time.LocalDateTime;

public class MedicalReportResponse {

    private Long id;
    private String originalFilename;
    private String fileType;
    private String uploadStatus;
    private LocalDateTime uploadedAt;

    public MedicalReportResponse() {
    }

    public MedicalReportResponse(Long id, String originalFilename, String fileType, String uploadStatus, LocalDateTime uploadedAt) {
        this.id = id;
        this.originalFilename = originalFilename;
        this.fileType = fileType;
        this.uploadStatus = uploadStatus;
        this.uploadedAt = uploadedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getOriginalFilename() { return originalFilename; }
    public void setOriginalFilename(String originalFilename) { this.originalFilename = originalFilename; }
    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }
    public String getUploadStatus() { return uploadStatus; }
    public void setUploadStatus(String uploadStatus) { this.uploadStatus = uploadStatus; }
    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(LocalDateTime uploadedAt) { this.uploadedAt = uploadedAt; }
}