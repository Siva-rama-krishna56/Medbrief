package com.medbrief.service;

import com.medbrief.dto.DoctorVisitSummaryRequest;
import com.medbrief.dto.DoctorVisitSummaryResponse;
import com.medbrief.entity.DoctorVisitSummary;
import com.medbrief.exception.AuthException;
import com.medbrief.repository.DoctorVisitSummaryRepository;
import com.medbrief.repository.MedicalReportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DoctorVisitSummaryService {

    private final DoctorVisitSummaryRepository visitRepository;
    private final MedicalReportRepository reportRepository;

    public DoctorVisitSummaryService(DoctorVisitSummaryRepository visitRepository,
                                     MedicalReportRepository reportRepository) {
        this.visitRepository = visitRepository;
        this.reportRepository = reportRepository;
    }

    @Transactional
    public DoctorVisitSummaryResponse create(Long patientId, DoctorVisitSummaryRequest request) {
        if (request.getReportId() != null) {
            boolean exists = reportRepository.findById(request.getReportId())
                .map(r -> r.getPatientId().equals(patientId))
                .orElse(false);
            if (!exists) {
                throw new AuthException("Report not found");
            }
        }

        DoctorVisitSummary v = new DoctorVisitSummary();
        v.setReportId(request.getReportId());
        v.setPatientId(patientId);
        v.setVisitDate(request.getVisitDate());
        v.setDoctorName(request.getDoctorName());
        v.setPurpose(request.getPurpose());
        v.setFindings(request.getFindings());
        v.setRecommendations(request.getRecommendations());
        v.setNextVisitDate(request.getNextVisitDate());
        v.setSummaryText(request.getSummaryText());
        v.setCreatedAt(LocalDateTime.now());

        DoctorVisitSummary saved = visitRepository.save(v);
        return toResponse(saved);
    }

    public List<DoctorVisitSummaryResponse> listForReport(Long patientId, Long reportId) {
        return visitRepository.findByReportId(reportId).stream()
            .filter(v -> v.getPatientId().equals(patientId))
            .map(this::toResponse)
            .toList();
    }

    public List<DoctorVisitSummaryResponse> listAll(Long patientId) {
        return visitRepository.findByPatientIdOrderByVisitDateDesc(patientId).stream()
            .map(this::toResponse)
            .toList();
    }

    private DoctorVisitSummaryResponse toResponse(DoctorVisitSummary v) {
        return new DoctorVisitSummaryResponse(
            v.getId(),
            v.getReportId(),
            v.getVisitDate(),
            v.getDoctorName(),
            v.getPurpose(),
            v.getFindings(),
            v.getRecommendations(),
            v.getNextVisitDate(),
            v.getSummaryText(),
            v.getCreatedAt()
        );
    }
}