package com.fa.training.medreminder.repository.contract;

import com.fa.training.medreminder.entity.Medicine;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IMedicineRepository extends JpaRepository<Medicine, Long> {
    Optional<Medicine> findById(Long id);
    boolean existsById(Long id);

    Page<Medicine> findByNameContainingIgnoreCase(String keyword, Pageable pageable);

}
