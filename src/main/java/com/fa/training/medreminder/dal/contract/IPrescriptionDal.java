package com.fa.training.medreminder.dal.contract;

import com.fa.training.medreminder.entity.Prescription;

import java.util.List;
import java.util.Optional;

public interface IPrescriptionDal {

    Prescription save(Prescription prescription);

    Optional<Prescription> findById(Long id);

    List<Prescription> findByDoctorId(Long doctorId);

    List<Prescription> findByPatientId(Long patientId);

    List<Prescription> findByDoctorIdAndPatientId(Long doctorId, Long patientId);

    void deleteById(Long id);
}
