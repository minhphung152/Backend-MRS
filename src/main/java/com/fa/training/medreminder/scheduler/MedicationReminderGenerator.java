package com.fa.training.medreminder.scheduler;

import com.fa.training.medreminder.entity.Account;
import com.fa.training.medreminder.entity.MedicationCalendar;
import com.fa.training.medreminder.entity.MedicationSchedule;
import com.fa.training.medreminder.entity.Notification;
import com.fa.training.medreminder.entity.enums.MealContext;
import com.fa.training.medreminder.entity.enums.MedicationStatus;
import com.fa.training.medreminder.entity.enums.NotificationType;
import com.fa.training.medreminder.repository.contract.IMedicationCalendarRepository;
import com.fa.training.medreminder.service.contract.INotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class MedicationReminderGenerator {

    private final IMedicationCalendarRepository medicationCalendarRepository;
    private final INotificationService notificationService;

    // Runs at 0th second of every single minute
    @Scheduled(cron = "0 * * * * *")
    public void generateReminders() {
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        // Look ahead 10 minutes so the user gets the notification before they need to take it
        LocalTime tenMinutesFromNow = now.plusMinutes(10);

        // Find all calendar records due right now
        List<MedicationCalendar> dueMedications = medicationCalendarRepository
                .findMedicationsDueForReminder(today, now, tenMinutesFromNow);

        // Generate notifications
        for (MedicationCalendar calendar : dueMedications) {
            Account receiver = calendar.getMedicationSchedule()
                    .getPrescriptionDetail().getPrescription().getPatient().getAccount();

            MedicationSchedule medicationSchedule = calendar.getMedicationSchedule();

            String medicineName = calendar.getMedicationSchedule()
                    .getPrescriptionDetail().getMedicine().getName();

            LocalTime takeTime = calendar.getMedicationSchedule().getTakeTime();
            String dosage = calendar.getMedicationSchedule().getPrescriptionDetail().getDosage();
            MealContext mealContext = calendar.getMedicationSchedule().getMealContext();

            String title = "Time to take " + medicineName;
            String description = String.format("Please take %s at %s (%s).", dosage, takeTime, mealContext);

            log.info("Automated reminder generated for Account ID {}: {}", receiver.getId(), title);

            // Save to Notifications table
            notificationService.createNotificationLog(new Notification(
                    null,
                    medicationSchedule,
                    receiver,
                    NotificationType.REMINDER,
                    title,
                    description,
                    false,
                    null,
                    null
            ));

            calendar.setStatus(MedicationStatus.REMINDED);
            medicationCalendarRepository.save(calendar);
        }
    }

    // Runs every 15 minutes
    @Scheduled(cron = "0 0/15 * * * *")
    public void markMissedMedications() {
        // Calculate exact cutoff using LocalDateTime to handle midnight crossing safely
        LocalDateTime graceLimitPoint = LocalDateTime.now().minusMinutes(60);

        LocalDate limitDate = graceLimitPoint.toLocalDate();
        LocalTime limitTime = graceLimitPoint.toLocalTime();

        log.info("Checking for missed medications before {} {}", limitDate, limitTime);

        List<MedicationCalendar> overdueMeds = medicationCalendarRepository.findOverdueMedications(limitDate, limitTime);

        if (overdueMeds.isEmpty()) {
            return;
        }

        for (MedicationCalendar calendar : overdueMeds) {
            // Update the status to MISSING
            calendar.setStatus(MedicationStatus.MISSING);

            // Generate notification for MISSING medication
            Account receiver = calendar.getMedicationSchedule()
                    .getPrescriptionDetail().getPrescription().getPatient().getAccount();

            String medicineName = calendar.getMedicationSchedule()
                    .getPrescriptionDetail().getMedicine().getName();

            String title = "Missing Medication: " + medicineName;
            String description = "You missed your scheduled dose. Please consult your doctor if you miss multiple doses.";

            MedicationSchedule medicationSchedule = calendar.getMedicationSchedule();

            notificationService.createNotificationLog(new Notification(
                    null,
                    medicationSchedule,
                    receiver,
                    NotificationType.REMINDER,
                    title,
                    description,
                    false,
                    null,
                    null
            ));
        }

        medicationCalendarRepository.saveAll(overdueMeds);

        log.info("Successfully marked {} overdue medications as MISSING", overdueMeds.size());
    }
}
