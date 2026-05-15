package com.fa.training.medreminder.dal.contract;

import com.fa.training.medreminder.entity.MedicationSchedule;

import java.util.List;

public interface IMedicationScheduleDal {

    MedicationSchedule save(MedicationSchedule schedule);

    List<MedicationSchedule> findByPrescriptionDetailId(Long prescriptionDetailId);

    void deleteByPrescriptionDetailId(Long prescriptionDetailId);
}
