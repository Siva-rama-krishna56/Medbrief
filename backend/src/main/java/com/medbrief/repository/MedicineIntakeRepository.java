package com.medbrief.repository;

import com.medbrief.entity.MedicineIntake;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface MedicineIntakeRepository extends JpaRepository<MedicineIntake, Long> {

    Optional<MedicineIntake> findByMedicineIdAndScheduledDateAndScheduledTime(
        Long medicineId, LocalDate scheduledDate, String scheduledTime
    );

    boolean existsByMedicineIdAndScheduledDateAndScheduledTime(
        Long medicineId, LocalDate scheduledDate, String scheduledTime
    );
}