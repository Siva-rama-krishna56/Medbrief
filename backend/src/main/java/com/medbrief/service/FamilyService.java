package com.medbrief.service;

import com.medbrief.dto.FamilyMemberResponse;
import com.medbrief.dto.FamilyMemberRequest;
import com.medbrief.dto.FamilyRequest;
import com.medbrief.dto.FamilyResponse;
import com.medbrief.entity.Family;
import com.medbrief.entity.FamilyMember;
import com.medbrief.entity.User;
import com.medbrief.exception.AuthException;
import com.medbrief.repository.DoctorVisitSummaryRepository;
import com.medbrief.repository.FamilyMemberRepository;
import com.medbrief.repository.FamilyRepository;
import com.medbrief.repository.MedicalReportRepository;
import com.medbrief.repository.MedicineRepository;
import com.medbrief.repository.FollowUpRepository;
import com.medbrief.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FamilyService {

    @Autowired
    private FamilyRepository familyRepository;

    @Autowired
    private FamilyMemberRepository familyMemberRepository;

    @Autowired
    private MedicalReportRepository medicalReportRepository;

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private FollowUpRepository followUpRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public FamilyResponse createFamily(Long userId, FamilyRequest request) {
        Family family = new Family();
        family.setName(request.getName());
        family.setCreatedByUserId(userId);
        family.setCreatedAt(LocalDateTime.now());
        Family saved = familyRepository.save(family);

        FamilyMember member = new FamilyMember();
        member.setFamilyId(saved.getId());
        member.setUserId(userId);
        member.setRoleInFamily("HEAD");
        member.setJoinedAt(LocalDateTime.now());
        familyMemberRepository.save(member);

        return new FamilyResponse(saved.getId(), saved.getName(), saved.getCreatedByUserId());
    }

    public List<FamilyResponse> getFamiliesForUser(Long userId) {
        List<FamilyMember> memberships = familyMemberRepository.findByUserId(userId);
        return memberships.stream()
            .map(fm -> {
                Family family = familyRepository.findById(fm.getFamilyId())
                    .orElseThrow(() -> new AuthException("Family not found"));
                return new FamilyResponse(family.getId(), family.getName(), family.getCreatedByUserId());
            })
            .collect(Collectors.toList());
    }

    public FamilyResponse getFamily(Long familyId, Long userId) {
        FamilyMember membership = familyMemberRepository.findByFamilyIdAndUserId(familyId, userId);
        if (membership == null) {
            throw new AuthException("You are not a member of this family");
        }
        Family family = familyRepository.findById(familyId)
            .orElseThrow(() -> new AuthException("Family not found"));
        return new FamilyResponse(family.getId(), family.getName(), family.getCreatedByUserId());
    }

    @Transactional
    public FamilyMemberResponse addFamilyMember(Long familyId, Long managerUserId, FamilyMemberRequest request) {
        FamilyMember managerMembership = familyMemberRepository.findByFamilyIdAndUserId(familyId, managerUserId);
        if (managerMembership == null) {
            throw new AuthException("You are not a member of this family");
        }

        if (familyMemberRepository.existsByFamilyIdAndUserId(familyId, managerUserId)) {
            // Check if user already exists in another family - for simplicity, allow
        }

        User user = new User();
        user.setFullName(request.getFullName());
        user.setRole("PATIENT");
        user.setManagedByUserId(managerUserId);
        user.setCreatedAt(LocalDateTime.now());
        User savedUser = userRepository.save(user);

        FamilyMember member = new FamilyMember();
        member.setFamilyId(familyId);
        member.setUserId(savedUser.getId());
        member.setRoleInFamily(request.getRelation() != null ? request.getRelation() : "MEMBER");
        member.setJoinedAt(LocalDateTime.now());
        FamilyMember savedMember = familyMemberRepository.save(member);

        return new FamilyMemberResponse(
            savedMember.getId(),
            savedMember.getFamilyId(),
            savedMember.getUserId(),
            savedUser.getFullName(),
            savedUser.getEmail(),
            savedMember.getRoleInFamily(),
            savedMember.getRoleInFamily()
        );
    }

    public List<FamilyMemberResponse> getFamilyMembers(Long familyId, Long userId) {
        FamilyMember membership = familyMemberRepository.findByFamilyIdAndUserId(familyId, userId);
        if (membership == null) {
            throw new AuthException("You are not a member of this family");
        }

        List<FamilyMember> members = familyMemberRepository.findByFamilyId(familyId);
        return members.stream()
            .map(fm -> {
                User user = userRepository.findById(fm.getUserId())
                    .orElseThrow(() -> new AuthException("User not found"));
                return new FamilyMemberResponse(
                    fm.getId(),
                    fm.getFamilyId(),
                    fm.getUserId(),
                    user.getFullName(),
                    user.getEmail(),
                    fm.getRoleInFamily(),
                    fm.getRoleInFamily()
                );
            })
            .collect(Collectors.toList());
    }

    @Transactional
    public void deleteFamily(Long familyId, Long userId) {
        FamilyMember membership = familyMemberRepository.findByFamilyIdAndUserId(familyId, userId);
        if (membership == null) {
            throw new AuthException("You are not a member of this family");
        }

        if (!membership.getRoleInFamily().equals("HEAD")) {
            throw new AuthException("Only family head can delete the family");
        }

        List<FamilyMember> members = familyMemberRepository.findByFamilyId(familyId);
        for (FamilyMember member : members) {
            // Unlink any records tied to this family member
            medicalReportRepository.unlinkFamilyMember(member.getId());
            medicineRepository.unlinkFamilyMember(member.getId());
            followUpRepository.unlinkFamilyMember(member.getId());

            User user = userRepository.findById(member.getUserId()).orElse(null);
            if (user != null && user.getManagedByUserId() != null && user.getManagedByUserId().equals(userId)) {
                user.setManagedByUserId(null);
                userRepository.save(user);
            }
        }
        familyMemberRepository.deleteAll(members);

        familyRepository.deleteById(familyId);
    }

    @Transactional
    public void removeFamilyMember(Long familyId, Long managerUserId, Long memberUserId) {
        FamilyMember managerMembership = familyMemberRepository.findByFamilyIdAndUserId(familyId, managerUserId);
        if (managerMembership == null) {
            throw new AuthException("You are not a member of this family");
        }

        if (!managerMembership.getRoleInFamily().equals("HEAD")) {
            throw new AuthException("Only family head can remove members");
        }

        FamilyMember member = familyMemberRepository.findByFamilyIdAndUserId(familyId, memberUserId);
        if (member == null) {
            throw new AuthException("Member not found in this family");
        }

        if (member.getRoleInFamily().equals("HEAD")) {
            throw new AuthException("Cannot remove family head");
        }

        familyMemberRepository.delete(member);

        User user = userRepository.findById(memberUserId)
            .orElse(null);
        if (user != null) {
            user.setManagedByUserId(null);
            userRepository.save(user);
        }
    }
}