package com.fa.training.medreminder.dal.contract;

import com.fa.training.medreminder.entity.Doctor;
import java.util.List;
import java.util.Optional;

public interface IDoctorDal {

    List<Doctor> getAllDoctors();

    Optional<Doctor> getDoctorById(Long id);

//    Optional<Doctor> getDoctorByAccountId(Long accountId);

    List<Doctor> getDoctorsByDepartment(String department);

    boolean existsByAccountId(Long accountId);

    Doctor saveDoctor(Doctor doctor);

    Doctor getDoctorByAccountId(Long accountId);
}
