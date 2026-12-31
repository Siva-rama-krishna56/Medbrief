package com.medbrief.controller;

import com.medbrief.dto.MessageResponse;
import com.medbrief.dto.MedicineRequest;
import com.medbrief.dto.MedicineResponse;
import com.medbrief.security.CurrentUserAccessor;
import com.medbrief.service.MedicineService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/medicines")
public class MedicineController {

    private final MedicineService medicineService;
    private final CurrentUserAccessor currentUser;

    public MedicineController(MedicineService medicineService, CurrentUserAccessor currentUser) {
        this.medicineService = medicineService;
        this.currentUser = currentUser;
    }

    @PostMapping
    public MedicineResponse create(@Valid @RequestBody MedicineRequest request) {
        return medicineService.create(currentUser.getUserId(), request);
    }

    @GetMapping
    public List<MedicineResponse> list(@RequestParam(required = false) Long familyMemberId) {
        if (familyMemberId != null) {
            return medicineService.listByFamilyMember(currentUser.getUserId(), familyMemberId);
        }
        return medicineService.list(currentUser.getUserId());
    }

    @PutMapping("/{id}")
    public MedicineResponse update(@PathVariable Long id, @Valid @RequestBody MedicineRequest request) {
        return medicineService.update(currentUser.getUserId(), id, request);
    }

    @DeleteMapping("/{id}")
    public MessageResponse delete(@PathVariable Long id) {
        return medicineService.delete(currentUser.getUserId(), id);
    }
}
