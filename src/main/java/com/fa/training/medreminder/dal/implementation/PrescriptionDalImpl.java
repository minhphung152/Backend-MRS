package com.fa.training.medreminder.dal.implementation;

import com.fa.training.medreminder.dal.contract.IPrescriptionDal;
import com.fa.training.medreminder.entity.Prescription;
import com.fa.training.medreminder.repository.contract.IPrescriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PrescriptionDalImpl implements IPrescriptionDal {

    private final IPrescriptionRepository prescriptionRepository;

    @Override
    public Prescription save(Prescription prescription) {
        return prescriptionRepository.save(prescription);
    }

    @Override
    public Optional<Prescription> findById(Long id) {
        return prescriptionRepository.findById(id);
    }

    @Override
    public List<Prescription> findByDoctorId(Long doctorId) {
        return prescriptionRepository.findByDoctorId(doctorId);
    }

    @Override
    public List<Prescription> findByPatientId(Long patientId) {
        return prescriptionRepository.findByPatientId(patientId);
    }

    @Override
    public List<Prescription> findByDoctorIdAndPatientId(Long doctorId, Long patientId) {
        return prescriptionRepository.findByDoctorIdAndPatientId(doctorId, patientId);
    }

    @Override
    public void deleteById(Long id) {
        prescriptionRepository.deleteById(id);
    }
}
