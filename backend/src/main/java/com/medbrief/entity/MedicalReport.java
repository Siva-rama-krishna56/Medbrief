package com.medbrief.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "medical_reports")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedicalReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "uploaded_by", nullable = false)
    private Long uploadedBy;

    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    @Column(name = "family_id")
    private Long familyId;

    @Column(name = "family_member_id")
    private Long familyMemberId;

    @Column(name = "original_filename")
    private String originalFilename;

    @Column(name = "stored_path")
    private String storedPath;

    @Column(name = "file_type")
    private String fileType;

    @Column(name = "upload_status")
    private String uploadStatus;

    @Column(name = "uploaded_at")
    private LocalDateTime uploadedAt;
}