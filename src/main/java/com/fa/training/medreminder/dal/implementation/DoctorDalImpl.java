package com.fa.training.medreminder.dal.implementation;

import com.fa.training.medreminder.dal.contract.IDoctorDal;
import com.fa.training.medreminder.entity.Doctor;
import com.fa.training.medreminder.repository.contract.IDoctorRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class DoctorDalImpl implements IDoctorDal {

    @Autowired
    private IDoctorRepository doctorRepository;

    @Override
    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    @Override
    public Optional<Doctor> getDoctorById(Long id) {
        return doctorRepository.findById(id);
    }

//    @Override
//    public Optional<Doctor> getDoctorByAccountId(Long accountId) {
//        return doctorRepository.findByAccountId(accountId);
//    }

    @Override
    public List<Doctor> getDoctorsByDepartment(String department) {
        return doctorRepository.findByDepartmentContaining(department);
    }

    @Override
    public Doctor saveDoctor(Doctor doctor) {
        return doctorRepository.save(doctor);
    }

    @Override
    public boolean existsByAccountId(Long accountId) {
        return doctorRepository.existsByAccountId(accountId);
    }

    @Override
    public Doctor getDoctorByAccountId(Long accountId) {
        return doctorRepository.findByAccountId(accountId);
    }
}
