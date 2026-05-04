package com.fa.training.medreminder.repository.contract;

import com.fa.training.medreminder.entity.Doctor;
import com.fa.training.medreminder.repository.IGenericRepository;
import java.util.List;

public interface IDoctorRepository extends IGenericRepository<Doctor, Long> {

    List<Doctor> findByDepartmentContaining(String department);

    boolean existsByAccountId(Long accountId);
}
