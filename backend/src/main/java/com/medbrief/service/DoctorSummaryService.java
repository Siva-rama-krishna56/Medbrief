package com.medbrief.service;

import com.medbrief.dto.DoctorSummary;
import com.medbrief.dto.DoctorSummary.DoctorFollowUp;
import com.medbrief.dto.DoctorSummary.DoctorLab;
import com.medbrief.dto.DoctorSummary.DoctorMedicine;
import com.medbrief.entity.Family;
import com.medbrief.entity.FamilyMember;
import com.medbrief.entity.MedicalReport;
import com.medbrief.entity.Medicine;
import com.medbrief.entity.ReportMeasurement;
import com.medbrief.entity.User;
import com.medbrief.entity.FollowUp;
import com.medbrief.repository.FamilyMemberRepository;
import com.medbrief.repository.FamilyRepository;
import com.medbrief.repository.MedicalReportRepository;
import com.medbrief.repository.MedicineRepository;
import com.medbrief.repository.ReportMeasurementRepository;
import com.medbrief.repository.FollowUpRepository;
import com.medbrief.repository.UserRepository;
import com.medbrief.util.RiskAssessment;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DoctorSummaryService {

    private final MedicalReportRepository reportRepository;
    private final ReportMeasurementRepository measurementRepository;
    private final MedicineRepository medicineRepository;
    private final FollowUpRepository followUpRepository;
    private final FamilyMemberRepository familyMemberRepository;
    private final FamilyRepository familyRepository;
    private final UserRepository userRepository;

    public DoctorSummaryService(MedicalReportRepository reportRepository,
                               ReportMeasurementRepository measurementRepository,
                               MedicineRepository medicineRepository,
                               FollowUpRepository followUpRepository,
                               FamilyMemberRepository familyMemberRepository,
                               FamilyRepository familyRepository,
                               UserRepository userRepository) {
        this.reportRepository = reportRepository;
        this.measurementRepository = measurementRepository;
        this.medicineRepository = medicineRepository;
        this.followUpRepository = followUpRepository;
        this.familyMemberRepository = familyMemberRepository;
        this.familyRepository = familyRepository;
        this.userRepository = userRepository;
    }

    public DoctorSummary getSummary(Long userId, Long familyMemberId) {
        List<MedicalReport> reports = reportRepository.findByUploadedBy(userId).stream()
            .filter(r -> familyMemberId == null || familyMemberId.equals(r.getFamilyMemberId()))
            .collect(Collectors.toList());

        List<ReportMeasurement> measurements = measurementRepository.findByPatientIdOrderByTestDateAsc(userId).stream()
            .filter(m -> m.getReportId() != null && reports.stream().anyMatch(r -> r.getId().equals(m.getReportId())))
            .collect(Collectors.toList());

        Map<String, List<ReportMeasurement>> byTest = measurements.stream()
            .collect(Collectors.groupingBy(m -> normalize(m.getTestName())));

        List<DoctorLab> labs = new ArrayList<>();
        for (Map.Entry<String, List<ReportMeasurement>> entry : byTest.entrySet()) {
            List<ReportMeasurement> items = entry.getValue().stream()
                .sorted(Comparator.comparing(ReportMeasurement::getTestDate)).toList();
            ReportMeasurement latest = items.get(items.size() - 1);
            RiskAssessment.Range risk = RiskAssessment.classify(
                latest.getTestName(), latest.getValue(), latest.getReferenceMin(), latest.getReferenceMax());
            labs.add(new DoctorLab(
                latest.getTestName(),
                latest.getValue(),
                latest.getUnit(),
                latest.getReferenceMin(),
                latest.getReferenceMax(),
                risk.status(),
                risk.reason(),
                latest.getTestDate(),
                risk.isOutOfRange()
            ));
        }
        labs.sort(Comparator.comparing(DoctorLab::getTestName));

        List<Medicine> medicines = medicineRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
            .filter(m -> familyMemberId == null || familyMemberId.equals(m.getFamilyMemberId()))
            .collect(Collectors.toList());

        List<DoctorMedicine> medicineDtos = medicines.stream().map(m -> new DoctorMedicine(
            m.getName(), m.getDosage(), m.getReminderTimes(), m.getStartDate(), m.getEndDate(),
            m.isActive(), m.getFamilyMemberId())).collect(Collectors.toList());

        List<FollowUp> followUps = followUpRepository.findByPatientIdOrderByDueDateAsc(userId).stream()
            .filter(f -> familyMemberId == null || familyMemberId.equals(f.getFamilyMemberId()))
            .collect(Collectors.toList());

        List<DoctorFollowUp> followUpDtos = followUps.stream().map(f -> new DoctorFollowUp(
            f.getTitle(), f.getDescription(), f.getType(), f.getDueDate(),
            f.getStatus() != null ? f.getStatus().name() : "PENDING", f.getFamilyMemberId()))
            .collect(Collectors.toList());

        String patientName;
        String relation;
        String familyName;
        String scope;
        if (familyMemberId != null) {
            FamilyMember member = familyMemberRepository.findById(familyMemberId).orElse(null);
            if (member == null) {
                patientName = "Unknown member";
                relation = "—";
                familyName = "—";
                scope = "Family member";
            } else {
                User user = userRepository.findById(member.getUserId()).orElse(null);
                patientName = user != null ? user.getFullName() : "Unknown member";
                relation = member.getRoleInFamily() != null ? member.getRoleInFamily() : "—";
                Family family = familyRepository.findById(member.getFamilyId()).orElse(null);
                familyName = family != null ? family.getName() : "—";
                scope = "Family member";
            }
        } else {
            User user = userRepository.findById(userId).orElse(null);
            patientName = user != null ? user.getFullName() : "Self";
            relation = "Self";
            familyName = "—";
            scope = "All Members / Self";
        }

        return new DoctorSummary(patientName, relation, familyName, scope, LocalDate.now(), labs,
            medicineDtos, followUpDtos, reports.size());
    }

    private static String normalize(String testName) {
        if (testName == null) return "";
        return testName.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }
}