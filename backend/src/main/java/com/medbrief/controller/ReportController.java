package com.medbrief.controller;

import com.medbrief.dto.MedicalReportResponse;
import com.medbrief.dto.MessageResponse;
import com.medbrief.entity.MedicalReport;
import com.medbrief.exception.AuthException;
import com.medbrief.repository.MedicalReportRepository;
import com.medbrief.repository.UserRepository;
import com.medbrief.service.FileStorageService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final FileStorageService fileStorageService;
    private final MedicalReportRepository medicalReportRepository;
    private final UserRepository userRepository;

    public ReportController(FileStorageService fileStorageService,
                            MedicalReportRepository medicalReportRepository,
                            UserRepository userRepository) {
        this.fileStorageService = fileStorageService;
        this.medicalReportRepository = medicalReportRepository;
        this.userRepository = userRepository;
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
            report.getUploadedAt()
        );
    }

    @PostMapping("/upload")
    public ResponseEntity<?> upload(@RequestParam MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body(new MessageResponse("File is required"));
        }

        Long userId = getCurrentUserId();
        FileStorageService.StoredFile stored = fileStorageService.store(file);

        MedicalReport report = new MedicalReport();
        report.setUploadedBy(userId);
        report.setPatientId(userId);
        report.setOriginalFilename(stored.originalFilename());
        report.setStoredPath(stored.storedPath());
        report.setFileType(stored.fileType());
        report.setUploadStatus("UPLOADED");
        report.setUploadedAt(LocalDateTime.now());

        MedicalReport saved = medicalReportRepository.save(report);
        return ResponseEntity.ok(toResponse(saved));
    }

    @GetMapping
    public List<MedicalReportResponse> list() {
        Long userId = getCurrentUserId();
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
}