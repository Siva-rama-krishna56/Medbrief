package com.medbrief.controller;

import com.medbrief.dto.MetricSummary;
import com.medbrief.dto.RiskAlert;
import com.medbrief.security.CurrentUserAccessor;
import com.medbrief.service.HealthMonitoringService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class MonitoringController {

    private final HealthMonitoringService monitoringService;
    private final CurrentUserAccessor currentUser;

    public MonitoringController(HealthMonitoringService monitoringService, CurrentUserAccessor currentUser) {
        this.monitoringService = monitoringService;
        this.currentUser = currentUser;
    }

    @GetMapping("/api/monitoring")
    public List<MetricSummary> monitoring(@RequestParam(required = false) Long familyMemberId) {
        return monitoringService.getMonitoring(currentUser.getUserId(), familyMemberId);
    }

    @GetMapping("/api/dashboard/risk-alerts")
    public List<RiskAlert> riskAlerts(@RequestParam(required = false) Long familyMemberId) {
        return monitoringService.getRiskAlerts(currentUser.getUserId(), familyMemberId);
    }
}