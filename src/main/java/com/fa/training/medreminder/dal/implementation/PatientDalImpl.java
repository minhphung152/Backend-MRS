package com.fa.training.medreminder.dal.implementation;

import com.fa.training.medreminder.dal.contract.IPatientDal;
import com.fa.training.medreminder.entity.Doctor;
import com.fa.training.medreminder.entity.Patient;
import com.fa.training.medreminder.repository.contract.IPatientRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PatientDalImpl implements IPatientDal {

    @Autowired
    private IPatientRepository patientRepository;

    @Override
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    @Override
    public Optional<Patient> getPatientById(Long id) {
        return patientRepository.findById(id);
    }

    @Override
    public List<Patient> getPatientsByDoctor(Long doctorId) {
        return patientRepository.findByAssignedDoctorId(doctorId);
    }

    @Override
    public Patient savePatient(Patient patient) {
        return patientRepository.save(patient);
    }
    
    @Override
    public boolean existsByAccountId(Long accountId) {
        return patientRepository.existsByAccountId(accountId);
    }

    @Override
    public boolean assignDoctorToPatient(Doctor doctor, Long patientId) {
        return patientRepository.assignDoctorToPatient(doctor, patientId) == 1;
    }

    @Override
    public Patient getPatientByAccountId(Long accountId) {
        return patientRepository.findByAccountId(accountId);
    }

    @Override
    public List<Patient> findAvailableForDoctor(Long doctorId) {
        return patientRepository.findByAssignedDoctorIsNullOrAssignedDoctorId(doctorId);
    }
}
