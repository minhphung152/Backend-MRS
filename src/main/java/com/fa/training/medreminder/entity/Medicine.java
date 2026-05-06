package com.fa.training.medreminder.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "medicine", indexes = {
        @Index(name = "idx_medicine_name", columnList = "name") // đặt index cho cột name
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Medicine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "dav_id", unique = true)
    private Long davId;

    @Column(name = "name", length = 1000)
    private String name;

    @Column(name = "active_ingredient", columnDefinition = "TEXT")
    private String activeIngredient;

    @Column(name = "strength", columnDefinition = "TEXT")
    private String strength;

    @Column(name = "dosage_form", length = 500)
    private String dosageForm;

    @Column(name = "pack", columnDefinition = "TEXT")
    private String pack;

    @OneToMany(mappedBy = "medicine", cascade = CascadeType.ALL)
    private List<PrescriptionDetail> prescriptionDetailList;

    @Builder.Default
    @Column(name = "is_active")
    private boolean isActive = true;
}
