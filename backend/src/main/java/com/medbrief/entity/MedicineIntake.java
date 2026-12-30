package com.medbrief.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "medicine_intakes",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"medicine_id", "scheduled_date", "scheduled_time"}
    )
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedicineIntake {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "medicine_id", nullable = false)
    private Long medicineId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "scheduled_date", nullable = false)
    private LocalDate scheduledDate;

    @Column(name = "scheduled_time", nullable = false, length = 8)
    private String scheduledTime;

    @Column(name = "taken", nullable = false)
    private boolean taken;

    @Column(name = "taken_at")
    private LocalDateTime takenAt;
}