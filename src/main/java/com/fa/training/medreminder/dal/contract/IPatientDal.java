package com.fa.training.medreminder.dal.contract;

import com.fa.training.medreminder.entity.Doctor;
import com.fa.training.medreminder.entity.Patient;
import java.util.List;
import java.util.Optional;

public interface IPatientDal {

    List<Patient> getAllPatients();

    Optional<Patient> getPatientById(Long id);

    List<Patient> getPatientsByDoctor(Long doctorId);

    boolean existsByAccountId(Long accountId);

    Patient savePatient(Patient patient);

    boolean assignDoctorToPatient(Doctor doctor, Long patientId);

    Patient getPatientByAccountId(Long accountId);

    List<Patient> findAvailableForDoctor(Long doctorId);
}
