package com.medbrief.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "report_measurements")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportMeasurement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "report_id", nullable = false)
    private Long reportId;

    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    @Column(name = "test_name", nullable = false)
    private String testName;

    @Column(name = "value", nullable = false)
    private String value;

    @Column(name = "unit")
    private String unit;

    @Column(name = "reference_min")
    private String referenceMin;

    @Column(name = "reference_max")
    private String referenceMax;

    @Column(name = "test_date", nullable = false)
    private LocalDate testDate;
}