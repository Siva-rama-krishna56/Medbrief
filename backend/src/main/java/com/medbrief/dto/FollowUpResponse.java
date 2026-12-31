package com.medbrief.dto;

import java.time.LocalDate;

public class FollowUpResponse {

    private Long id;
    private String title;
    private String description;
    private String type;
    private LocalDate dueDate;
    private String status;
    private Long familyMemberId;

    public FollowUpResponse() {
    }

    public FollowUpResponse(Long id, String title, String description, String type,
                            LocalDate dueDate, String status, Long familyMemberId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.type = type;
        this.dueDate = dueDate;
        this.status = status;
        this.familyMemberId = familyMemberId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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