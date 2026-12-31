package com.medbrief.controller;

import com.medbrief.dto.FollowUpRequest;
import com.medbrief.dto.FollowUpResponse;
import com.medbrief.security.CurrentUserAccessor;
import com.medbrief.service.FollowUpService;
import jakarta.validation.Valid;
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
@RequestMapping("/api/followups")
public class FollowUpController {

    private final FollowUpService followUpService;
    private final CurrentUserAccessor currentUser;

    public FollowUpController(FollowUpService followUpService, CurrentUserAccessor currentUser) {
        this.followUpService = followUpService;
        this.currentUser = currentUser;
    }

    @PostMapping
    public FollowUpResponse create(@Valid @RequestBody FollowUpRequest request) {
        return followUpService.create(currentUser.getUserId(), request);
    }

    @GetMapping
    public List<FollowUpResponse> list(@RequestParam(required = false) Long familyMemberId) {
        if (familyMemberId != null) {
            return followUpService.listByFamilyMember(currentUser.getUserId(), familyMemberId);
        }
        return followUpService.list(currentUser.getUserId());
    }

    @GetMapping("/pending")
    public List<FollowUpResponse> listPending() {
        return followUpService.listPending(currentUser.getUserId());
    }

    @PutMapping("/{id}/status")
    public FollowUpResponse toggleStatus(@PathVariable Long id) {
        return followUpService.toggleStatus(currentUser.getUserId(), id);
    }
}
