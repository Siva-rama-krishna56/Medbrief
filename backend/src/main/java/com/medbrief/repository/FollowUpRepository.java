package com.medbrief.repository;

import com.medbrief.entity.FollowUp;
import com.medbrief.entity.FollowUp.FollowUpStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FollowUpRepository extends JpaRepository<FollowUp, Long> {

    List<FollowUp> findByPatientIdOrderByDueDateAsc(Long patientId);

    List<FollowUp> findByPatientIdAndStatusOrderByDueDateAsc(Long patientId, FollowUpStatus status);

    Optional<FollowUp> findByIdAndPatientId(Long id, Long patientId);

    List<FollowUp> findByPatientIdAndFamilyMemberIdOrderByDueDateAsc(Long patientId, Long familyMemberId);

    @Transactional
    @Modifying
    @Query("UPDATE FollowUp f SET f.familyMemberId = NULL WHERE f.familyMemberId = ?1")
    void unlinkFamilyMember(Long familyMemberId);
}