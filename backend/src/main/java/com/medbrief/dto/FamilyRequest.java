package com.medbrief.dto;

public class FamilyRequest {

    @jakarta.validation.constraints.NotBlank(message = "Family name is required")
    @jakarta.validation.constraints.Size(max = 100, message = "Family name must not exceed 100 characters")
    private String name;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}