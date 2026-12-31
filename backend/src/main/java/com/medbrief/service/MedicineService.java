package com.medbrief.service;

import com.medbrief.dto.AlertResponse;
import com.medbrief.dto.IntakeRequest;
import com.medbrief.dto.MedicineRequest;
import com.medbrief.dto.MedicineResponse;
import com.medbrief.dto.ReminderResponse;
import com.medbrief.entity.Medicine;
import com.medbrief.entity.MedicineIntake;
import com.medbrief.exception.AuthException;
import com.medbrief.exception.BadRequestException;
import com.medbrief.repository.MedicineIntakeRepository;
import com.medbrief.repository.MedicineRepository;
import com.medbrief.dto.MessageResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class MedicineService {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final MedicineRepository medicineRepository;
    private final MedicineIntakeRepository intakeRepository;

    public MedicineService(MedicineRepository medicineRepository, MedicineIntakeRepository intakeRepository) {
        this.medicineRepository = medicineRepository;
        this.intakeRepository = intakeRepository;
    }

    @Transactional
    public MedicineResponse create(Long userId, MedicineRequest request) {
        List<String> times = parseTimes(request.getReminderTimes());
        validateDates(request.getStartDate(), request.getEndDate());

        Medicine medicine = new Medicine();
        medicine.setUserId(userId);
        medicine.setName(request.getName().trim());
        medicine.setDosage(request.getDosage());
        medicine.setReminderTimes(String.join(",", times));
        medicine.setStartDate(request.getStartDate());
        medicine.setEndDate(request.getEndDate());
        medicine.setActive(request.isActive());
        medicine.setFamilyMemberId(request.getFamilyMemberId());
        medicine.setCreatedAt(LocalDateTime.now());

        return toResponse(medicineRepository.save(medicine));
    }

    public List<MedicineResponse> listByFamilyMember(Long userId, Long familyMemberId) {
        return medicineRepository.findByUserIdAndFamilyMemberIdOrderByCreatedAtDesc(userId, familyMemberId).stream()
            .map(this::toResponse)
            .toList();
    }

    public List<MedicineResponse> list(Long userId) {
        return medicineRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional
    public MedicineResponse update(Long userId, Long id, MedicineRequest request) {
        Medicine medicine = medicineRepository.findByIdAndUserId(id, userId)
            .orElseThrow(() -> new AuthException("Medicine not found"));
        List<String> times = parseTimes(request.getReminderTimes());
        validateDates(request.getStartDate(), request.getEndDate());

        medicine.setName(request.getName().trim());
        medicine.setDosage(request.getDosage());
        medicine.setReminderTimes(String.join(",", times));
        medicine.setStartDate(request.getStartDate());
        medicine.setEndDate(request.getEndDate());
        medicine.setActive(request.isActive());

        return toResponse(medicineRepository.save(medicine));
    }

    public MessageResponse delete(Long userId, Long id) {
        Medicine medicine = medicineRepository.findByIdAndUserId(id, userId)
            .orElseThrow(() -> new AuthException("Medicine not found"));
        medicineRepository.delete(medicine);
        return new MessageResponse("Medicine deleted");
    }

    public List<ReminderResponse> remindersForToday(Long userId) {
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();
        List<ReminderResponse> reminders = new ArrayList<>();

        for (Medicine medicine : medicineRepository.findByUserIdAndActiveTrue(userId)) {
            if (medicine.getStartDate().isAfter(today)) {
                continue;
            }
            if (medicine.getEndDate() != null && medicine.getEndDate().isBefore(today)) {
                continue;
            }
            for (String time : parseTimes(medicine.getReminderTimes())) {
                Optional<MedicineIntake> intake = intakeRepository
                    .findByMedicineIdAndScheduledDateAndScheduledTime(medicine.getId(), today, time);
                boolean taken = intake.map(MedicineIntake::isTaken).orElse(false);
                boolean overdue = !taken && now.toLocalTime().isAfter(LocalTime.parse(time));
                reminders.add(new ReminderResponse(
                    medicine.getId(), medicine.getName(), medicine.getDosage(), time, today, taken, overdue
                ));
            }
        }

        reminders.sort(Comparator.comparing(ReminderResponse::getTime));
        return reminders;
    }

    @Transactional
    public MessageResponse markTaken(Long userId, Long medicineId, IntakeRequest request) {
        Medicine medicine = medicineRepository.findByIdAndUserId(medicineId, userId)
            .orElseThrow(() -> new AuthException("Medicine not found"));
        String time = normalizeTime(request.getTime());

        Optional<MedicineIntake> existing = intakeRepository
            .findByMedicineIdAndScheduledDateAndScheduledTime(medicineId, request.getDate(), time);

        MedicineIntake intake = existing.orElseGet(() -> {
            MedicineIntake created = new MedicineIntake();
            created.setMedicineId(medicineId);
            created.setUserId(userId);
            created.setScheduledDate(request.getDate());
            created.setScheduledTime(time);
            created.setTaken(false);
            return created;
        });

        intake.setTaken(true);
        intake.setTakenAt(LocalDateTime.now());
        intakeRepository.save(intake);
        return new MessageResponse("Dose marked as taken");
    }

    public List<AlertResponse> alerts(Long userId) {
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();
        List<AlertResponse> alerts = new ArrayList<>();

        for (Medicine medicine : medicineRepository.findByUserIdAndActiveTrue(userId)) {
            boolean ended = medicine.getEndDate() != null && medicine.getEndDate().isBefore(today);
            boolean notStarted = medicine.getStartDate().isAfter(today);

            if (!ended && !notStarted) {
                for (String time : parseTimes(medicine.getReminderTimes())) {
                    LocalDateTime scheduled = today.atTime(LocalTime.parse(time));
                    boolean taken = intakeRepository.existsByMedicineIdAndScheduledDateAndScheduledTime(
                        medicine.getId(), today, time
                    );
                    if (scheduled.isBefore(now) && !taken) {
                        String dosage = medicine.getDosage() == null || medicine.getDosage().isBlank()
                            ? "" : " " + medicine.getDosage();
                        alerts.add(new AlertResponse(
                            "MISSED_DOSE",
                            "HIGH",
                            "Missed dose: " + medicine.getName() + dosage + " at " + time + ".",
                            medicine.getName(),
                            today
                        ));
                    }
                }
            }

            if (ended) {
                alerts.add(new AlertResponse(
                    "COURSE_ENDED",
                    "MEDIUM",
                    "Medication " + medicine.getName()
                        + " course ended on " + medicine.getEndDate()
                        + ". Please review with your provider.",
                    medicine.getName(),
                    medicine.getEndDate()
                ));
            }

            if (medicine.getStartDate().isAfter(today) && !medicine.getStartDate().isAfter(today.plusDays(3))) {
                alerts.add(new AlertResponse(
                    "STARTING_SOON",
                    "LOW",
                    "Medication " + medicine.getName() + " starts on " + medicine.getStartDate() + ".",
                    medicine.getName(),
                    medicine.getStartDate()
                ));
            }
        }

        return alerts;
    }

    private List<String> parseTimes(String reminderTimes) {
        String[] parts = reminderTimes.split(",");
        List<String> times = new ArrayList<>();
        for (String part : parts) {
            if (!part.trim().isEmpty()) {
                times.add(normalizeTime(part));
            }
        }
        if (times.isEmpty()) {
            throw new BadRequestException("At least one reminder time is required");
        }
        return times;
    }

    private String normalizeTime(String raw) {
        String value = raw == null ? "" : raw.trim();
        if (value.isEmpty()) {
            throw new BadRequestException("Reminder time is required");
        }
        for (String pattern : new String[] {"HH:mm", "H:mm"}) {
            try {
                return LocalTime.parse(value, DateTimeFormatter.ofPattern(pattern)).format(TIME_FORMAT);
            } catch (DateTimeParseException ignored) {
                // try next pattern
            }
        }
        throw new BadRequestException("Invalid reminder time '" + value + "'. Use HH:mm (e.g., 08:00).");
    }

    private void validateDates(LocalDate startDate, LocalDate endDate) {
        if (endDate != null && endDate.isBefore(startDate)) {
            throw new BadRequestException("End date cannot be before start date");
        }
    }

    private MedicineResponse toResponse(Medicine medicine) {
        return new MedicineResponse(
            medicine.getId(),
            medicine.getName(),
            medicine.getDosage(),
            medicine.getReminderTimes(),
            medicine.getStartDate(),
            medicine.getEndDate(),
            medicine.isActive(),
            medicine.getCreatedAt(),
            medicine.getFamilyMemberId()
        );
    }
}