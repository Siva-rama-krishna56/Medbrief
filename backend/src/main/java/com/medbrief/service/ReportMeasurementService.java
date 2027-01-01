package com.medbrief.service;

import com.medbrief.dto.MeasurementComparison;
import com.medbrief.dto.MeasurementTrendEntry;
import com.medbrief.dto.ReportMeasurementRequest;
import com.medbrief.dto.ReportMeasurementResponse;
import com.medbrief.entity.ReportMeasurement;
import com.medbrief.exception.AuthException;
import com.medbrief.exception.BadRequestException;
import com.medbrief.repository.MedicalReportRepository;
import com.medbrief.repository.ReportMeasurementRepository;
import com.medbrief.util.RiskAssessment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportMeasurementService {

    private final ReportMeasurementRepository measurementRepository;
    private final MedicalReportRepository reportRepository;

    public ReportMeasurementService(ReportMeasurementRepository measurementRepository,
                                    MedicalReportRepository reportRepository) {
        this.measurementRepository = measurementRepository;
        this.reportRepository = reportRepository;
    }

    @Transactional
    public ReportMeasurementResponse create(Long patientId, ReportMeasurementRequest request) {
        if (request.getReportId() != null) {
            boolean exists = reportRepository.findById(request.getReportId())
                .map(r -> r.getPatientId().equals(patientId))
                .orElse(false);
            if (!exists) {
                throw new AuthException("Report not found");
            }
        }

        ReportMeasurement m = new ReportMeasurement();
        m.setReportId(request.getReportId());
        m.setPatientId(patientId);
        m.setTestName(request.getTestName());
        m.setValue(request.getValue());
        m.setUnit(request.getUnit());
        m.setReferenceMin(request.getReferenceMin());
        m.setReferenceMax(request.getReferenceMax());
        m.setTestDate(request.getTestDate());

        ReportMeasurement saved = measurementRepository.save(m);
        return toResponse(saved);
    }

    public List<ReportMeasurementResponse> listForReport(Long patientId, Long reportId) {
        return measurementRepository.findByReportId(reportId).stream()
            .filter(m -> m.getPatientId().equals(patientId))
            .map(this::toResponse)
            .toList();
    }

    public List<ReportMeasurementResponse> listAll(Long patientId) {
        return measurementRepository.findByPatientIdOrderByTestDateAsc(patientId).stream()
            .map(this::toResponse)
            .toList();
    }

    public List<MeasurementComparison> compare(Long patientId, Long familyMemberId) {
        List<ReportMeasurement> all = measurementRepository.findByPatientIdOrderByTestDateAsc(patientId);

        if (familyMemberId != null) {
            // keep only measurements whose report is linked to the selected family member
            all = all.stream().filter(m -> {
                if (m.getReportId() == null) return false;
                return reportRepository.findById(m.getReportId())
                    .map(r -> familyMemberId.equals(r.getFamilyMemberId()))
                    .orElse(false);
            }).toList();
        }

        Map<String, List<ReportMeasurement>> byTest = all.stream()
            .collect(Collectors.groupingBy(ReportMeasurement::getTestName));

        List<MeasurementComparison> result = new ArrayList<>();
        byTest.forEach((testName, measurements) -> {
            String unit = measurements.stream()
                .map(ReportMeasurement::getUnit)
                .filter(u -> u != null && !u.isBlank())
                .findFirst()
                .orElse(null);

            List<MeasurementTrendEntry> trend = measurements.stream()
                .sorted(Comparator.comparing(ReportMeasurement::getTestDate))
                .map(m -> {
                    RiskAssessment.Range risk = RiskAssessment.classify(
                        m.getTestName(), m.getValue(), m.getReferenceMin(), m.getReferenceMax());
                    return new MeasurementTrendEntry(
                        m.getTestDate(),
                        m.getValue(),
                        m.getUnit(),
                        statusFor(m),
                        risk.status(),
                        risk.reason()
                    );
                })
                .collect(Collectors.toList());

            result.add(new MeasurementComparison(testName, unit, trend));
        });

        result.sort(Comparator.comparing(MeasurementComparison::getTestName));
        return result;
    }

    private String statusFor(ReportMeasurement m) {
        try {
            BigDecimal value = new BigDecimal(m.getValue());
            BigDecimal min = parse(m.getReferenceMin());
            BigDecimal max = parse(m.getReferenceMax());

            if (min != null && value.compareTo(min) < 0) {
                return "LOW";
            }
            if (max != null && value.compareTo(max) > 0) {
                return "HIGH";
            }
            return "NORMAL";
        } catch (Exception e) {
            return "UNKNOWN";
        }
    }

    private BigDecimal parse(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        return new BigDecimal(s);
    }

    private ReportMeasurementResponse toResponse(ReportMeasurement m) {
        RiskAssessment.Range risk = RiskAssessment.classify(
            m.getTestName(), m.getValue(), m.getReferenceMin(), m.getReferenceMax());
        return new ReportMeasurementResponse(
            m.getId(),
            m.getReportId(),
            m.getTestName(),
            m.getValue(),
            m.getUnit(),
            m.getReferenceMin(),
            m.getReferenceMax(),
            m.getTestDate(),
            statusFor(m),
            risk.status(),
            risk.reason()
        );
    }
}