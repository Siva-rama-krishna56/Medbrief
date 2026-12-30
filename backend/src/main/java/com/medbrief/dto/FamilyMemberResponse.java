package com.medbrief.dto;

public class FamilyMemberResponse {

    private Long id;
    private Long familyId;
    private Long userId;
    private String fullName;
    private String email;
    private String relation;
    private String roleInFamily;

    public FamilyMemberResponse() {
    }

    public FamilyMemberResponse(Long id, Long familyId, Long userId, String fullName, String email, String relation, String roleInFamily) {
        this.id = id;
        this.familyId = familyId;
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.relation = relation;
        this.roleInFamily = roleInFamily;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getFamilyId() { return familyId; }
    public void setFamilyId(Long familyId) { this.familyId = familyId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRelation() { return relation; }
    public void setRelation(String relation) { this.relation = relation; }
    public String getRoleInFamily() { return roleInFamily; }
    public void setRoleInFamily(String roleInFamily) { this.roleInFamily = roleInFamily; }
}