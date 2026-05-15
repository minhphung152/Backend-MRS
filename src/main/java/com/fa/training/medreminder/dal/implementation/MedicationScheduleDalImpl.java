package com.fa.training.medreminder.dal.implementation;

import com.fa.training.medreminder.dal.contract.IMedicationScheduleDal;
import com.fa.training.medreminder.entity.MedicationSchedule;
import com.fa.training.medreminder.repository.contract.IMedicationScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class MedicationScheduleDalImpl implements IMedicationScheduleDal {

    private final IMedicationScheduleRepository medicationScheduleRepository;

    @Override
    public MedicationSchedule save(MedicationSchedule schedule) {
        return medicationScheduleRepository.save(schedule);
    }

    @Override
    public List<MedicationSchedule> findByPrescriptionDetailId(Long prescriptionDetailId) {
        return medicationScheduleRepository.findByPrescriptionDetailId(prescriptionDetailId);
    }

    @Override
    public void deleteByPrescriptionDetailId(Long prescriptionDetailId) {
        medicationScheduleRepository.deleteByPrescriptionDetailId(prescriptionDetailId);
    }
}
