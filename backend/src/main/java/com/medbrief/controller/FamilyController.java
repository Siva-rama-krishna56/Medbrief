package com.medbrief.controller;

import com.medbrief.dto.FamilyMemberRequest;
import com.medbrief.dto.FamilyMemberResponse;
import com.medbrief.dto.FamilyRequest;
import com.medbrief.dto.FamilyResponse;
import com.medbrief.dto.MessageResponse;
import com.medbrief.entity.User;
import com.medbrief.repository.UserRepository;
import com.medbrief.service.FamilyService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/families")
public class FamilyController {

    @Autowired
    private FamilyService familyService;

    @Autowired
    private UserRepository userRepository;

    private Long getCurrentUserId() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof String) {
            User user = userRepository.findByEmail((String) principal)
                .orElseThrow(() -> new RuntimeException("User not found"));
            return user.getId();
        }
        throw new RuntimeException("Authentication required");
    }

    @PostMapping
    public ResponseEntity<FamilyResponse> createFamily(@Valid @RequestBody FamilyRequest request) {
        Long userId = getCurrentUserId();
        FamilyResponse family = familyService.createFamily(userId, request);
        return ResponseEntity.ok(family);
    }

    @GetMapping
    public ResponseEntity<List<FamilyResponse>> getFamilies() {
        Long userId = getCurrentUserId();
        List<FamilyResponse> families = familyService.getFamiliesForUser(userId);
        return ResponseEntity.ok(families);
    }

    @GetMapping("/{familyId}")
    public ResponseEntity<FamilyResponse> getFamily(@PathVariable Long familyId) {
        Long userId = getCurrentUserId();
        FamilyResponse family = familyService.getFamily(familyId, userId);
        return ResponseEntity.ok(family);
    }

    @GetMapping("/{familyId}/members")
    public ResponseEntity<List<FamilyMemberResponse>> getFamilyMembers(@PathVariable Long familyId) {
        Long userId = getCurrentUserId();
        List<FamilyMemberResponse> members = familyService.getFamilyMembers(familyId, userId);
        return ResponseEntity.ok(members);
    }

    @PostMapping("/{familyId}/members")
    public ResponseEntity<FamilyMemberResponse> addFamilyMember(
            @PathVariable Long familyId,
            @Valid @RequestBody FamilyMemberRequest request) {
        Long userId = getCurrentUserId();
        FamilyMemberResponse member = familyService.addFamilyMember(familyId, userId, request);
        return ResponseEntity.ok(member);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteFamily(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        familyService.deleteFamily(id, userId);
        return ResponseEntity.ok(new MessageResponse("Family deleted"));
    }

    @DeleteMapping("/{familyId}/members/{memberUserId}")
    public ResponseEntity<MessageResponse> removeFamilyMember(
            @PathVariable Long familyId,
            @PathVariable Long memberUserId) {
        Long userId = getCurrentUserId();
        familyService.removeFamilyMember(familyId, userId, memberUserId);
        return ResponseEntity.ok(new MessageResponse("Member removed from family"));
    }
}