package com.medbrief.controller;

import com.medbrief.dto.MedicalReportResponse;
import com.medbrief.dto.MessageResponse;
import com.medbrief.dto.ReportMeasurementRequest;
import com.medbrief.entity.MedicalReport;
import com.medbrief.exception.AuthException;
import com.medbrief.repository.DoctorVisitSummaryRepository;
import com.medbrief.repository.FamilyMemberRepository;
import com.medbrief.repository.MedicalReportRepository;
import com.medbrief.repository.ReportMeasurementRepository;
import com.medbrief.repository.UserRepository;
import com.medbrief.dto.ExplanationItem;
import com.medbrief.service.FileStorageService;
import com.medbrief.service.MedicalExplanationService;
import com.medbrief.service.PdfMeasurementExtractorService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final FileStorageService fileStorageService;
    private final PdfMeasurementExtractorService pdfExtractorService;
    private final MedicalReportRepository medicalReportRepository;
    private final ReportMeasurementRepository reportMeasurementRepository;
    private final DoctorVisitSummaryRepository doctorVisitSummaryRepository;
    private final UserRepository userRepository;
    private final FamilyMemberRepository familyMemberRepository;
    private final MedicalExplanationService medicalExplanationService;

    public ReportController(FileStorageService fileStorageService,
                            PdfMeasurementExtractorService pdfExtractorService,
                            MedicalReportRepository medicalReportRepository,
                            ReportMeasurementRepository reportMeasurementRepository,
                            DoctorVisitSummaryRepository doctorVisitSummaryRepository,
                            UserRepository userRepository,
                            FamilyMemberRepository familyMemberRepository,
                            MedicalExplanationService medicalExplanationService) {
        this.fileStorageService = fileStorageService;
        this.pdfExtractorService = pdfExtractorService;
        this.medicalReportRepository = medicalReportRepository;
        this.reportMeasurementRepository = reportMeasurementRepository;
        this.doctorVisitSummaryRepository = doctorVisitSummaryRepository;
        this.userRepository = userRepository;
        this.familyMemberRepository = familyMemberRepository;
        this.medicalExplanationService = medicalExplanationService;
    }

    private Long getCurrentUserId() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof String) {
            return userRepository.findByEmail((String) principal)
                .orElseThrow(() -> new AuthException("User not found"))
                .getId();
        }
        throw new AuthException("Authentication required");
    }

    private MedicalReportResponse toResponse(MedicalReport report) {
        return new MedicalReportResponse(
            report.getId(),
            report.getOriginalFilename(),
            report.getFileType(),
            report.getUploadStatus(),
            report.getUploadedAt(),
            report.getFamilyMemberId()
        );
    }

    @PostMapping("/upload")
    public ResponseEntity<?> upload(@RequestParam MultipartFile file,
                                    @RequestParam(required = false) Long familyMemberId) {
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body(new MessageResponse("File is required"));
        }

        Long userId = getCurrentUserId();

        // Verify family member ownership if provided
        if (familyMemberId != null) {
            boolean memberOwned = familyMemberRepository.isOwnedByUser(familyMemberId, userId);
            if (!memberOwned) {
                return ResponseEntity.badRequest().body(new MessageResponse("Family member not found or not owned by you"));
            }
        }

        FileStorageService.StoredFile stored = fileStorageService.store(file);

        MedicalReport report = new MedicalReport();
        report.setUploadedBy(userId);
        report.setPatientId(userId);
        report.setFamilyMemberId(familyMemberId);
        report.setOriginalFilename(stored.originalFilename());
        report.setStoredPath(stored.storedPath());
        report.setFileType(stored.fileType());
        report.setUploadStatus("UPLOADED");
        report.setUploadedAt(LocalDateTime.now());

        MedicalReport saved = medicalReportRepository.save(report);
        return ResponseEntity.ok(toResponse(saved));
    }

    @GetMapping
    public List<MedicalReportResponse> list(@RequestParam(required = false) Long familyMemberId) {
        Long userId = getCurrentUserId();
        if (familyMemberId != null) {
            return medicalReportRepository.findByUploadedByAndFamilyMemberId(userId, familyMemberId).stream()
                .map(this::toResponse)
                .toList();
        }
        return medicalReportRepository.findByUploadedBy(userId).stream()
            .map(this::toResponse)
            .toList();
    }

    @GetMapping("/{id}")
    public MedicalReportResponse get(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        MedicalReport report = medicalReportRepository.findByIdAndUploadedBy(id, userId)
            .orElseThrow(() -> new AuthException("Report not found"));
        return toResponse(report);
    }

    @GetMapping("/{id}/explanations")
    public List<ExplanationItem> explanations(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        MedicalReport report = medicalReportRepository.findByIdAndUploadedBy(id, userId)
            .orElseThrow(() -> new AuthException("Report not found"));
        List<com.medbrief.entity.ReportMeasurement> measurements =
            reportMeasurementRepository.findByReportId(id);
        return medicalExplanationService.explainReport(measurements);
    }

    @PostMapping("/{id}/extract-measurements")
    public ResponseEntity<?> extractMeasurements(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        MedicalReport report = medicalReportRepository.findByIdAndUploadedBy(id, userId)
            .orElseThrow(() -> new AuthException("Report not found"));

        List<PdfMeasurementExtractorService.ExtractedMeasurement> extracted =
            pdfExtractorService.extractFromPdf(report.getStoredPath());

        List<ReportMeasurementRequest> result = new ArrayList<>();
        for (PdfMeasurementExtractorService.ExtractedMeasurement em : extracted) {
            ReportMeasurementRequest req = new ReportMeasurementRequest();
            req.setTestName(em.testName);
            req.setValue(em.value);
            req.setUnit(em.unit);
            req.setReferenceMin(em.referenceMin);
            req.setReferenceMax(em.referenceMax);
            req.setTestDate(em.testDate);
            result.add(req);
        }

        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        MedicalReport report = medicalReportRepository.findByIdAndUploadedBy(id, userId)
            .orElseThrow(() -> new AuthException("Report not found"));

        // Delete linked child records first to avoid FK constraint violations
        List<com.medbrief.entity.ReportMeasurement> measurements =
            reportMeasurementRepository.findByReportId(id);
        reportMeasurementRepository.deleteAll(measurements);

        List<com.medbrief.entity.DoctorVisitSummary> visits =
            doctorVisitSummaryRepository.findByReportId(id);
        doctorVisitSummaryRepository.deleteAll(visits);

        // Safely delete the uploaded file from disk
        fileStorageService.delete(report.getStoredPath());

        // Delete the report record
        medicalReportRepository.delete(report);

        return ResponseEntity.ok(new MessageResponse("Report deleted successfully"));
    }
}
