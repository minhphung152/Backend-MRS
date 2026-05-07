package com.fa.training.medreminder.entity;

import com.fa.training.medreminder.entity.enums.MedicationStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "medication_calendar")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicationCalendar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = " medication_schedule_id", nullable = false)
    private MedicationSchedule medicationSchedule;

    @Column(nullable = false)
    private LocalDate scheduledDate;

    @Column(nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private MedicationStatus status;

    private LocalDateTime takenAt;

    @Column(columnDefinition = "TEXT")
    private String patientNote;

//    private boolean isReminderSent = false;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
