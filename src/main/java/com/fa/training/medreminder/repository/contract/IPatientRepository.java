package com.fa.training.medreminder.repository.contract;

import com.fa.training.medreminder.entity.Doctor;
import com.fa.training.medreminder.entity.Patient;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface IPatientRepository extends JpaRepository<Patient, Long> {

    List<Patient> findByAssignedDoctorId(Long doctorId);

    boolean existsByAccountId(Long accountId);

    @Transactional
    @Modifying
    @Query("UPDATE Patient p SET p.assignedDoctor = :doctor WHERE p.id = :patientId")
    int assignDoctorToPatient(@Param("doctor") Doctor doctor, @Param("patientId") Long patientId);

    Patient findByAccountId(Long accountId);

    List<Patient> findByAssignedDoctorIsNullOrAssignedDoctorId(Long doctorId);
}
