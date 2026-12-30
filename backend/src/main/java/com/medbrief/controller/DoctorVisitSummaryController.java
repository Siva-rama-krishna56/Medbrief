package com.medbrief.controller;

import com.medbrief.dto.DoctorVisitSummaryRequest;
import com.medbrief.dto.DoctorVisitSummaryResponse;
import com.medbrief.security.CurrentUserAccessor;
import com.medbrief.service.DoctorVisitSummaryService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reports/{reportId}/visits")
public class DoctorVisitSummaryController {

    private final DoctorVisitSummaryService visitService;
    private final CurrentUserAccessor currentUser;

    public DoctorVisitSummaryController(DoctorVisitSummaryService visitService,
                                        CurrentUserAccessor currentUser) {
        this.visitService = visitService;
        this.currentUser = currentUser;
    }

    @PostMapping
    public DoctorVisitSummaryResponse add(@PathVariable Long reportId,
                                          @Valid @RequestBody DoctorVisitSummaryRequest request) {
        request.setReportId(reportId);
        return visitService.create(currentUser.getUserId(), request);
    }

    @GetMapping
    public List<DoctorVisitSummaryResponse> list(@PathVariable Long reportId) {
        return visitService.listForReport(currentUser.getUserId(), reportId);
    }
}