package com.medbrief.dto;

public class FamilyResponse {

    private Long id;
    private String name;
    private Long createdByUserId;

    public FamilyResponse() {
    }

    public FamilyResponse(Long id, String name, Long createdByUserId) {
        this.id = id;
        this.name = name;
        this.createdByUserId = createdByUserId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Long getCreatedByUserId() { return createdByUserId; }
    public void setCreatedByUserId(Long createdByUserId) { this.createdByUserId = createdByUserId; }
}