package com.fa.training.medreminder.repository.contract;

import com.fa.training.medreminder.entity.MedicationCalendar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface IMedicationCalendarRepository extends JpaRepository<MedicationCalendar, Long> {

    // Finds medication scheduled for today, not taken yet, due in the next X minutes
    @Query("""
        SELECT mc FROM MedicationCalendar mc
        JOIN FETCH mc.medicationSchedule ms
        JOIN FETCH ms.prescriptionDetail pd
        JOIN FETCH pd.medicine med
        JOIN FETCH pd.prescription p
        JOIN FETCH p.patient pat
        WHERE mc.scheduledDate = :today
        AND mc.status = 'NOT_YET'
        AND mc.isReminderSent = false
        AND ms.takeTime BETWEEN :now AND :timeWindow
    """)
    List<MedicationCalendar> findMedicationsDueForReminder(
            @Param("today") LocalDate today,
            @Param("now") LocalTime now,
            @Param("timeWindow") LocalTime timeWindow
    );
}
