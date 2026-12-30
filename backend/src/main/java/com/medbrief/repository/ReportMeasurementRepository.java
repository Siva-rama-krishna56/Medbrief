package com.medbrief.repository;

import com.medbrief.entity.ReportMeasurement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReportMeasurementRepository extends JpaRepository<ReportMeasurement, Long> {

    List<ReportMeasurement> findByPatientIdOrderByTestDateAsc(Long patientId);

    List<ReportMeasurement> findByPatientIdAndTestNameOrderByTestDateAsc(Long patientId, String testName);

    List<ReportMeasurement> findByReportId(Long reportId);

    Optional<ReportMeasurement> findByIdAndPatientId(Long id, Long patientId);
}