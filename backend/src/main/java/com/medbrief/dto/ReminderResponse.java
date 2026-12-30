package com.medbrief.dto;

import java.time.LocalDate;

public class ReminderResponse {

    private Long medicineId;
    private String medicineName;
    private String dosage;
    private String time;
    private LocalDate date;
    private boolean taken;
    private boolean overdue;

    public ReminderResponse() {
    }

    public ReminderResponse(Long medicineId, String medicineName, String dosage, String time,
                            LocalDate date, boolean taken, boolean overdue) {
        this.medicineId = medicineId;
        this.medicineName = medicineName;
        this.dosage = dosage;
        this.time = time;
        this.date = date;
        this.taken = taken;
        this.overdue = overdue;
    }

    public Long getMedicineId() { return medicineId; }
    public void setMedicineId(Long medicineId) { this.medicineId = medicineId; }
    public String getMedicineName() { return medicineName; }
    public void setMedicineName(String medicineName) { this.medicineName = medicineName; }
    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }
    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public boolean isTaken() { return taken; }
    public void setTaken(boolean taken) { this.taken = taken; }
    public boolean isOverdue() { return overdue; }
    public void setOverdue(boolean overdue) { this.overdue = overdue; }
}