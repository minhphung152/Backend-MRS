package com.fa.training.medreminder.repository.contract;

import com.fa.training.medreminder.entity.MedicationSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IMedicationScheduleRepository extends JpaRepository<MedicationSchedule, Long> {
    List<MedicationSchedule> findByPrescriptionDetailId(Long prescriptionDetailId);

    void deleteByPrescriptionDetailId(Long prescriptionDetailId);
}
