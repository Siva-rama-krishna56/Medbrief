package com.medbrief.repository;

import com.medbrief.entity.DoctorVisitSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorVisitSummaryRepository extends JpaRepository<DoctorVisitSummary, Long> {

    List<DoctorVisitSummary> findByPatientIdOrderByVisitDateDesc(Long patientId);

    List<DoctorVisitSummary> findByReportId(Long reportId);

    Optional<DoctorVisitSummary> findByIdAndPatientId(Long id, Long patientId);
}