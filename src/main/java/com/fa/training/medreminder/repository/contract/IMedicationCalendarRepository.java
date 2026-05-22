package com.fa.training.medreminder.repository.contract;

import com.fa.training.medreminder.entity.MedicationCalendar;
import com.fa.training.medreminder.repository.projection.ComplianceStatsProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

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
        JOIN FETCH pat.account acc
        WHERE mc.scheduledDate = :today
        AND mc.status = 'NOT_YET'
        AND ms.takeTime BETWEEN :now AND :timeWindow
    """)
    List<MedicationCalendar> findMedicationsDueForReminder(
            @Param("today") LocalDate today,
            @Param("now") LocalTime now,
            @Param("timeWindow") LocalTime timeWindow
    );

    // Finds overdue medications, with status NOT_YET and expired time.
    // We should account for pills missed today, as well as pills
    // missed yesterday (in case the server was turned off overnight).
    // Use a Grace Period: give the patients 60 minutes to click "TAKEN"
    @Query("""
        SELECT mc FROM MedicationCalendar mc
        JOIN FETCH mc.medicationSchedule ms
        JOIN FETCH ms.prescriptionDetail pd
        JOIN FETCH pd.medicine med
        JOIN FETCH pd.prescription p
        JOIN FETCH p.patient pat
        JOIN FETCH pat.account acc
        WHERE mc.status IN ('NOT_YET', 'REMINDED')
        AND (
        mc.scheduledDate < :limitDate
        OR (mc.scheduledDate = :limitDate AND ms.takeTime <= :limitTime)
        )
    """)
    List<MedicationCalendar> findOverdueMedications(
            @Param("limitDate") LocalDate limitDate,
            @Param("limitTime") LocalTime limitTime
    );

    @Query("""
        SELECT mc FROM MedicationCalendar mc
        JOIN FETCH mc.medicationSchedule ms
        JOIN FETCH ms.prescriptionDetail pd
        JOIN FETCH pd.prescription p
        JOIN FETCH p.patient pat
        JOIN FETCH pat.account acc
        WHERE acc.username = :username
        AND mc.scheduledDate BETWEEN :startDate AND :endDate
        ORDER BY mc.scheduledDate ASC, ms.takeTime ASC
""")
    List<MedicationCalendar> findUserCalendarsByDateRange(
            @Param("username") String username,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("""
        SELECT
            COUNT(mc.id) as totalDoses,
            SUM(CASE WHEN mc.status = 'TAKEN' THEN 1 ELSE 0 END) AS takenDoses
        FROM MedicationCalendar mc
        JOIN mc.medicationSchedule ms
        JOIN ms.prescriptionDetail pd
        JOIN pd.prescription p
        JOIN p.patient pat
        JOIN pat.account acc
        WHERE acc.username = :username
        AND p.id = :prescriptionId
        AND mc.scheduledDate <= CURRENT_DATE
""")
    Object[][] getComplianceStats(
            @Param("prescriptionId") Long prescriptionId,
            @Param("username") String username
    );

    @Query("""
        SELECT mc FROM MedicationCalendar mc
        JOIN mc.medicationSchedule ms
        JOIN ms.prescriptionDetail pd
        JOIN pd.prescription p
        WHERE p.id = :prescriptionId
        AND mc.status = 'NOT_YET'
    """)
    List<MedicationCalendar> findPendingSchedules(@Param("prescriptionId") Long prescriptionId);

    @Query("""
        SELECT mc FROM MedicationCalendar mc
        JOIN FETCH mc.medicationSchedule ms
        JOIN FETCH ms.prescriptionDetail pd
        JOIN FETCH pd.medicine med
        JOIN FETCH pd.prescription p
        JOIN FETCH p.patient pat
        JOIN FETCH pat.account acc
        WHERE p.id = :prescriptionId
        ORDER BY mc.scheduledDate ASC, ms.takeTime ASC
    """)
    List<MedicationCalendar> findByPrescriptionIdWithDetails(@Param("prescriptionId") Long prescriptionId);

    @Query("""
        SELECT mc FROM MedicationCalendar mc
        JOIN FETCH mc.medicationSchedule ms
        JOIN FETCH ms.prescriptionDetail pd
        JOIN FETCH pd.prescription p
        JOIN FETCH p.patient pat
        JOIN FETCH pat.account acc
        WHERE ms.id = :scheduleId
        AND mc.scheduledDate = :scheduledDate
    """)
    Optional<MedicationCalendar> findByScheduleIdAndDate(
            @Param("scheduleId") Long scheduleId,
            @Param("scheduledDate") LocalDate scheduledDate
    );

    @Query("""
        SELECT mc FROM MedicationCalendar mc
        JOIN FETCH mc.medicationSchedule ms
        JOIN FETCH ms.prescriptionDetail pd
        JOIN FETCH pd.medicine med
        JOIN FETCH pd.prescription p
        JOIN FETCH p.patient pat
        JOIN FETCH pat.account acc
        WHERE acc.username = :username
        AND (:year IS NULL OR YEAR(mc.scheduledDate) = :year)
        AND (:month IS NULL OR MONTH(mc.scheduledDate) = :month)
        AND (:day IS NULL OR DAY(mc.scheduledDate) = :day)
        ORDER BY mc.scheduledDate ASC, ms.takeTime ASC
    """)
    List<MedicationCalendar> findByUsernameWithDateFilters(
            @Param("username") String username,
            @Param("year") Integer year,
            @Param("month") Integer month,
            @Param("day") Integer day
    );

    @Query("""
        SELECT mc FROM MedicationCalendar mc
        JOIN FETCH mc.medicationSchedule ms
        JOIN FETCH ms.prescriptionDetail pd
        JOIN FETCH pd.medicine med
        JOIN FETCH pd.prescription p
        JOIN FETCH p.patient pat
        JOIN FETCH pat.account acc
        WHERE (:year IS NULL OR YEAR(mc.scheduledDate) = :year)
        AND (:month IS NULL OR MONTH(mc.scheduledDate) = :month)
        AND (:day IS NULL OR DAY(mc.scheduledDate) = :day)
        ORDER BY mc.scheduledDate ASC, ms.takeTime ASC
    """)
    List<MedicationCalendar> findAllWithDateFilters(
            @Param("year") Integer year,
            @Param("month") Integer month,
            @Param("day") Integer day
    );

    @Query("""
        SELECT 
            COUNT(mc.id) as totalDoses, 
            SUM(CASE WHEN mc.status = 'TAKEN' THEN 1 ELSE 0 END) as takenDoses
        FROM MedicationCalendar mc
        JOIN mc.medicationSchedule ms
        JOIN ms.prescriptionDetail pd
        JOIN pd.prescription p
        JOIN p.patient pat
        JOIN pat.account acc
        WHERE acc.username = :username
        AND mc.scheduledDate >= :startDate
        AND mc.scheduledDate <= CURRENT_DATE
    """)
    ComplianceStatsProjection getGlobalComplianceStats(
            @Param("username") String username,
            @Param("startDate") LocalDate startDate
    );

    @Query("""
        SELECT mc FROM MedicationCalendar mc
        JOIN FETCH mc.medicationSchedule ms
        JOIN FETCH ms.prescriptionDetail pd
        JOIN FETCH pd.medicine med
        JOIN FETCH pd.prescription p
        JOIN FETCH p.patient pat
        JOIN FETCH pat.account acc
        WHERE acc.username = :username
        AND mc.scheduledDate >= :startDate
        AND mc.scheduledDate <= :endDate
        AND mc.status IN ('TAKEN', 'MISSING', 'SKIPPED')
        ORDER BY mc.scheduledDate DESC, ms.takeTime DESC
    """)
    List<MedicationCalendar> getPatientHistory(
            @Param("username") String username,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
