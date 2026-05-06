package com.fa.training.medreminder.repository.contract;

import com.fa.training.medreminder.entity.Doctor;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IDoctorRepository extends JpaRepository<Doctor, Long> {

    List<Doctor> findByDepartmentContaining(String department);

    boolean existsByAccountId(Long accountId);

    Optional<Doctor> findByAccountId(Long accountId);
}
