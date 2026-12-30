package com.medbrief.controller;

import com.medbrief.dto.IntakeRequest;
import com.medbrief.dto.MessageResponse;
import com.medbrief.dto.ReminderResponse;
import com.medbrief.security.CurrentUserAccessor;
import com.medbrief.service.MedicineService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reminders")
public class ReminderController {

    private final MedicineService medicineService;
    private final CurrentUserAccessor currentUser;

    public ReminderController(MedicineService medicineService, CurrentUserAccessor currentUser) {
        this.medicineService = medicineService;
        this.currentUser = currentUser;
    }

    @GetMapping("/today")
    public List<ReminderResponse> today() {
        return medicineService.remindersForToday(currentUser.getUserId());
    }

    @PostMapping("/{medicineId}/intakes")
    public MessageResponse markTaken(@PathVariable Long medicineId, @Valid @RequestBody IntakeRequest request) {
        return medicineService.markTaken(currentUser.getUserId(), medicineId, request);
    }
}