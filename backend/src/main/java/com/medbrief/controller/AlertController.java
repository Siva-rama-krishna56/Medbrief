package com.medbrief.controller;

import com.medbrief.dto.AlertResponse;
import com.medbrief.security.CurrentUserAccessor;
import com.medbrief.service.MedicineService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {

    private final MedicineService medicineService;
    private final CurrentUserAccessor currentUser;

    public AlertController(MedicineService medicineService, CurrentUserAccessor currentUser) {
        this.medicineService = medicineService;
        this.currentUser = currentUser;
    }

    @GetMapping
    public List<AlertResponse> list() {
        return medicineService.alerts(currentUser.getUserId());
    }
}