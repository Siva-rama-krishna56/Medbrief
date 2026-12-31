package com.medbrief.repository;

import com.medbrief.entity.MedicalReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface MedicalReportRepository extends JpaRepository<MedicalReport, Long> {

    List<MedicalReport> findByUploadedBy(Long uploadedBy);

    Optional<MedicalReport> findByIdAndUploadedBy(Long id, Long uploadedBy);

    List<MedicalReport> findByUploadedByAndFamilyMemberId(Long uploadedBy, Long familyMemberId);

    @Transactional
    @Modifying
    @Query("UPDATE MedicalReport r SET r.familyMemberId = NULL WHERE r.familyMemberId = ?1")
    void unlinkFamilyMember(Long familyMemberId);
}