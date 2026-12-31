package com.medbrief.service;

import com.medbrief.dto.FollowUpRequest;
import com.medbrief.dto.FollowUpResponse;
import com.medbrief.entity.FollowUp;
import com.medbrief.exception.AuthException;
import com.medbrief.repository.FollowUpRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FollowUpService {

    private final FollowUpRepository followUpRepository;

    public FollowUpService(FollowUpRepository followUpRepository) {
        this.followUpRepository = followUpRepository;
    }

    @Transactional
    public FollowUpResponse create(Long patientId, FollowUpRequest request) {
        FollowUp f = new FollowUp();
        f.setPatientId(patientId);
        f.setFamilyMemberId(request.getFamilyMemberId());
        f.setTitle(request.getTitle());
        f.setDescription(request.getDescription());
        f.setType(request.getType());
        f.setDueDate(request.getDueDate());
        f.setStatus(FollowUp.FollowUpStatus.PENDING);

        FollowUp saved = followUpRepository.save(f);
        return toResponse(saved);
    }

    public List<FollowUpResponse> listByFamilyMember(Long patientId, Long familyMemberId) {
        return followUpRepository.findByPatientIdAndFamilyMemberIdOrderByDueDateAsc(patientId, familyMemberId).stream()
            .map(this::toResponse)
            .toList();
    }

    public List<FollowUpResponse> list(Long patientId) {
        return followUpRepository.findByPatientIdOrderByDueDateAsc(patientId).stream()
            .map(this::toResponse)
            .toList();
    }

    public List<FollowUpResponse> listPending(Long patientId) {
        return followUpRepository.findByPatientIdAndStatusOrderByDueDateAsc(
            patientId, FollowUp.FollowUpStatus.PENDING).stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional
    public FollowUpResponse toggleStatus(Long patientId, Long id) {
        FollowUp f = followUpRepository.findByIdAndPatientId(id, patientId)
            .orElseThrow(() -> new AuthException("Follow-up not found"));
        f.setStatus(f.getStatus() == FollowUp.FollowUpStatus.PENDING
            ? FollowUp.FollowUpStatus.COMPLETED
            : FollowUp.FollowUpStatus.PENDING);
        return toResponse(followUpRepository.save(f));
    }

    private FollowUpResponse toResponse(FollowUp f) {
        return new FollowUpResponse(
            f.getId(),
            f.getTitle(),
            f.getDescription(),
            f.getType(),
            f.getDueDate(),
            f.getStatus().name(),
            f.getFamilyMemberId()
        );
    }
}