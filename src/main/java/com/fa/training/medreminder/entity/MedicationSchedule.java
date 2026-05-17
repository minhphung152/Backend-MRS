package com.fa.training.medreminder.entity;

import com.fa.training.medreminder.entity.enums.MealContext;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Entity
@Table(name = "medication_schedule")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class MedicationSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "prescription_detail_id", nullable = false)
    private PrescriptionDetail prescriptionDetail;

    @Column(nullable = false)
    private LocalTime takeTime;

    @Column(length = 20, nullable = false)
    @Enumerated(EnumType.STRING)
    private MealContext mealContext;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @ToString.Exclude
    @OneToMany(mappedBy = "medicationSchedule", cascade = CascadeType.ALL)
    private List<MedicationCalendar> medicationCalendarList;

    @ToString.Exclude
    @OneToMany(mappedBy = "medicationSchedule", cascade = CascadeType.ALL)
    private List<Notification> notifications;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
