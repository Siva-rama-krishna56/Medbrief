package com.medbrief.service;

import com.medbrief.dto.MeasurementTrendEntry;
import com.medbrief.dto.MetricSummary;
import com.medbrief.dto.RiskAlert;
import com.medbrief.entity.MedicalReport;
import com.medbrief.entity.ReportMeasurement;
import com.medbrief.repository.MedicalReportRepository;
import com.medbrief.repository.ReportMeasurementRepository;
import com.medbrief.repository.FamilyMemberRepository;
import com.medbrief.repository.UserRepository;
import com.medbrief.entity.User;
import com.medbrief.util.RiskAssessment;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class HealthMonitoringService {

    private final ReportMeasurementRepository measurementRepository;
    private final MedicalReportRepository reportRepository;
    private final FamilyMemberRepository familyMemberRepository;
    private final UserRepository userRepository;

    public HealthMonitoringService(ReportMeasurementRepository measurementRepository,
                                   MedicalReportRepository reportRepository,
                                   FamilyMemberRepository familyMemberRepository,
                                   UserRepository userRepository) {
        this.measurementRepository = measurementRepository;
        this.reportRepository = reportRepository;
        this.familyMemberRepository = familyMemberRepository;
        this.userRepository = userRepository;
    }

    private static final Map<String, String> CATEGORIES = new LinkedHashMap<>();
    static {
        CATEGORIES.put("glucose", "Blood Sugar / Diabetes");
        CATEGORIES.put("hba1c", "Blood Sugar / Diabetes");
        CATEGORIES.put("glycated hemoglobin", "Blood Sugar / Diabetes");
        CATEGORIES.put("glycated haemoglobin", "Blood Sugar / Diabetes");
        CATEGORIES.put("systolic", "Blood Pressure");
        CATEGORIES.put("diastolic", "Blood Pressure");
        CATEGORIES.put("blood pressure", "Blood Pressure");
        CATEGORIES.put("cholesterol", "Cholesterol / Lipids");
        CATEGORIES.put("ldl", "Cholesterol / Lipids");
        CATEGORIES.put("hdl", "Cholesterol / Lipids");
        CATEGORIES.put("triglyceride", "Cholesterol / Lipids");
        CATEGORIES.put("hemoglobin", "Other Vitals / Labs");
        CATEGORIES.put("haemoglobin", "Other Vitals / Labs");
        CATEGORIES.put("creatinine", "Other Vitals / Labs");
        CATEGORIES.put("ast", "Other Vitals / Labs");
        CATEGORIES.put("alt", "Other Vitals / Labs");
        CATEGORIES.put("urea", "Other Vitals / Labs");
        CATEGORIES.put("uric acid", "Other Vitals / Labs");
        CATEGORIES.put("tsh", "Other Vitals / Labs");
        CATEGORIES.put("sodium", "Other Vitals / Labs");
        CATEGORIES.put("potassium", "Other Vitals / Labs");
    }

    public List<MetricSummary> getMonitoring(Long userId, Long familyMemberId) {
        List<ReportMeasurement> all = measurementRepository.findByPatientIdOrderByTestDateAsc(userId);

        Map<Long, MedicalReport> reportsById = new HashMap<>();
        List<ReportMeasurement> filtered = new ArrayList<>();
        for (ReportMeasurement m : all) {
            if (m.getReportId() == null) continue;
            MedicalReport report = reportRepository.findById(m.getReportId()).orElse(null);
            if (report == null) continue;
            reportsById.put(m.getId(), report);
            if (familyMemberId != null && !familyMemberId.equals(report.getFamilyMemberId())) {
                continue;
            }
            filtered.add(m);
        }

        Map<String, List<ReportMeasurement>> byTest = filtered.stream()
            .collect(Collectors.groupingBy(m -> normalize(m.getTestName())));

        List<MetricSummary> result = new ArrayList<>();
        for (Map.Entry<String, List<ReportMeasurement>> entry : byTest.entrySet()) {
            List<ReportMeasurement> items = entry.getValue().stream()
                .sorted(Comparator.comparing(ReportMeasurement::getTestDate))
                .toList();
            ReportMeasurement latest = items.get(items.size() - 1);
            ReportMeasurement previous = items.size() > 1 ? items.get(items.size() - 2) : null;

            RiskAssessment.Range risk = RiskAssessment.classify(
                latest.getTestName(), latest.getValue(), latest.getReferenceMin(), latest.getReferenceMax());

            String trend = "UNKNOWN";
            if (previous != null) {
                BigDecimal curr = parse(latest.getValue());
                BigDecimal prev = parse(previous.getValue());
                if (curr != null && prev != null) {
                    int cmp = curr.compareTo(prev);
                    trend = cmp > 0 ? "UP" : cmp < 0 ? "DOWN" : "STABLE";
                }
            }

            String unit = latest.getUnit();
            if (unit == null || unit.isBlank()) {
                unit = items.stream()
                    .map(ReportMeasurement::getUnit)
                    .filter(u -> u != null && !u.isBlank())
                    .findFirst()
                    .orElse(null);
            }

            List<MeasurementTrendEntry> recent = items.stream()
                .map(m -> {
                    RiskAssessment.Range r = RiskAssessment.classify(
                        m.getTestName(), m.getValue(), m.getReferenceMin(), m.getReferenceMax());
                    return new MeasurementTrendEntry(m.getTestDate(), m.getValue(), m.getUnit(), r.status(), r.status(), r.reason());
                })
                .collect(Collectors.toList());

            result.add(new MetricSummary(
                latest.getTestName(),
                categoryFor(latest.getTestName()),
                unit,
                latest.getValue(),
                latest.getReferenceMin(),
                latest.getReferenceMax(),
                risk.status(),
                risk.reason(),
                trend,
                previous != null ? previous.getValue() : null,
                (long) items.size(),
                recent
            ));
        }

        result.sort(Comparator.comparing(MetricSummary::getTestName));
        return result;
    }

    public List<RiskAlert> getRiskAlerts(Long userId, Long familyMemberId) {
        List<ReportMeasurement> all = measurementRepository.findByPatientIdOrderByTestDateAsc(userId);
        List<RiskAlert> alerts = new ArrayList<>();
        for (ReportMeasurement m : all) {
            if (m.getReportId() == null) continue;
            MedicalReport report = reportRepository.findById(m.getReportId()).orElse(null);
            if (report == null) continue;
            if (familyMemberId != null && !familyMemberId.equals(report.getFamilyMemberId())) continue;

            RiskAssessment.Range risk = RiskAssessment.classify(
                m.getTestName(), m.getValue(), m.getReferenceMin(), m.getReferenceMax());
            if (risk.isOutOfRange()) {
                String memberName = "Unassigned";
                if (report.getFamilyMemberId() != null) {
                    memberName = familyMemberRepository.findById(report.getFamilyMemberId())
                        .flatMap(fm -> userRepository.findById(fm.getUserId()))
                        .map(User::getFullName)
                        .filter(n -> n != null && !n.isBlank())
                        .orElse("Unassigned");
                }
                alerts.add(new RiskAlert(
                    m.getId(),
                    m.getReportId(),
                    report.getFamilyMemberId(),
                    memberName,
                    m.getTestName(),
                    m.getValue(),
                    m.getUnit(),
                    m.getReferenceMin(),
                    m.getReferenceMax(),
                    risk.status(),
                    risk.reason(),
                    m.getTestDate(),
                    report.getOriginalFilename()
                ));
            }
        }
        alerts.sort(Comparator.comparing(RiskAlert::getTestDate).reversed());
        return alerts;
    }

    private static String normalize(String testName) {
        if (testName == null) return "";
        return testName.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }

    private static BigDecimal parse(String value) {
        if (value == null) return null;
        String cleaned = value.replaceAll("[^0-9eE+\\-\\.]", "");
        if (cleaned.isEmpty()) return null;
        try {
            return new BigDecimal(cleaned);
        } catch (Exception e) {
            return null;
        }
    }

    private static String categoryFor(String testName) {
        if (testName == null) return "Other Vitals / Labs";
        String key = testName.trim().toLowerCase(Locale.ROOT).replaceAll("\\s*\\([^)]*\\)", "").trim();
        for (Map.Entry<String, String> entry : CATEGORIES.entrySet()) {
            if (key.contains(entry.getKey())) return entry.getValue();
        }
        return "Other Vitals / Labs";
    }
}