package com.medbrief.repository;

import com.medbrief.entity.FamilyMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FamilyMemberRepository extends JpaRepository<FamilyMember, Long> {

    @Query("SELECT fm FROM FamilyMember fm WHERE fm.familyId = :familyId")
    List<FamilyMember> findByFamilyId(Long familyId);

    @Query("SELECT fm FROM FamilyMember fm WHERE fm.userId = :userId")
    List<FamilyMember> findByUserId(Long userId);

    @Query("SELECT fm FROM FamilyMember fm WHERE fm.familyId = :familyId AND fm.userId = :userId")
    FamilyMember findByFamilyIdAndUserId(Long familyId, Long userId);

    boolean existsByFamilyIdAndUserId(Long familyId, Long userId);
}