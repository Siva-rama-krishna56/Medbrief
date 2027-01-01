package com.medbrief.controller;

import com.medbrief.dto.MeasurementComparison;
import com.medbrief.security.CurrentUserAccessor;
import com.medbrief.service.ReportMeasurementService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/comparison")
public class ComparisonController {

    private final ReportMeasurementService measurementService;
    private final CurrentUserAccessor currentUser;

    public ComparisonController(ReportMeasurementService measurementService,
                                CurrentUserAccessor currentUser) {
        this.measurementService = measurementService;
        this.currentUser = currentUser;
    }

    @GetMapping
    public List<MeasurementComparison> comparison(@RequestParam(required = false) Long familyMemberId) {
        return measurementService.compare(currentUser.getUserId(), familyMemberId);
    }
}