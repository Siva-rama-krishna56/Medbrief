package com.medbrief.controller;

import com.medbrief.dto.ReportMeasurementRequest;
import com.medbrief.dto.ReportMeasurementResponse;
import com.medbrief.security.CurrentUserAccessor;
import com.medbrief.service.ReportMeasurementService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/reports/{reportId}/measurements")
public class ReportMeasurementController {

    private final ReportMeasurementService measurementService;
    private final CurrentUserAccessor currentUser;

    public ReportMeasurementController(ReportMeasurementService measurementService,
                                       CurrentUserAccessor currentUser) {
        this.measurementService = measurementService;
        this.currentUser = currentUser;
    }

    @PostMapping
    public ReportMeasurementResponse add(@PathVariable Long reportId,
                                         @Valid @RequestBody ReportMeasurementRequest request) {
        request.setReportId(reportId);
        return measurementService.create(currentUser.getUserId(), request);
    }

    @PostMapping("/bulk")
    public List<ReportMeasurementResponse> bulkSave(@PathVariable Long reportId,
                                                     @Valid @RequestBody List<ReportMeasurementRequest> requests) {
        List<ReportMeasurementResponse> results = new ArrayList<>();
        for (ReportMeasurementRequest req : requests) {
            req.setReportId(reportId);
            results.add(measurementService.create(currentUser.getUserId(), req));
        }
        return results;
    }

    @GetMapping
    public List<ReportMeasurementResponse> list(@PathVariable Long reportId) {
        return measurementService.listForReport(currentUser.getUserId(), reportId);
    }
}