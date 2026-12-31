package com.medbrief.repository;

import com.medbrief.entity.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface MedicineRepository extends JpaRepository<Medicine, Long> {

    List<Medicine> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Medicine> findByUserIdAndActiveTrue(Long userId);

    Optional<Medicine> findByIdAndUserId(Long id, Long userId);

    List<Medicine> findByUserIdAndFamilyMemberIdOrderByCreatedAtDesc(Long userId, Long familyMemberId);

    @Transactional
    @Modifying
    @Query("UPDATE Medicine m SET m.familyMemberId = NULL WHERE m.familyMemberId = ?1")
    void unlinkFamilyMember(Long familyMemberId);
}