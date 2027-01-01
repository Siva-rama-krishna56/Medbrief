package com.medbrief.controller;

import com.medbrief.dto.DoctorSummary;
import com.medbrief.security.CurrentUserAccessor;
import com.medbrief.service.DoctorSummaryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DoctorSummaryController {

    private final DoctorSummaryService summaryService;
    private final CurrentUserAccessor currentUser;

    public DoctorSummaryController(DoctorSummaryService summaryService, CurrentUserAccessor currentUser) {
        this.summaryService = summaryService;
        this.currentUser = currentUser;
    }

    @GetMapping("/api/summary/doctor")
    public DoctorSummary doctorSummary(@RequestParam(required = false) Long familyMemberId) {
        return summaryService.getSummary(currentUser.getUserId(), familyMemberId);
    }
}