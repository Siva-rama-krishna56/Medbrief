package com.medbrief.repository;

import com.medbrief.entity.MedicalReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MedicalReportRepository extends JpaRepository<MedicalReport, Long> {

    List<MedicalReport> findByUploadedBy(Long uploadedBy);

    Optional<MedicalReport> findByIdAndUploadedBy(Long id, Long uploadedBy);
}