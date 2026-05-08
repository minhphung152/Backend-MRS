package com.fa.training.medreminder.repository.contract;

import com.fa.training.medreminder.entity.Medicine;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface IMedicineRepository extends JpaRepository<Medicine, Long> {
    Optional<Medicine> findByDavId(Long id);
    boolean existsById(Long id);

    Page<Medicine> findByNameContainingIgnoreCase(String keyword, Pageable pageable);

    List<Medicine> findByDavIdIn(List<Long> davIds);

    Page<Medicine> findByActive(Boolean active, Pageable pageable);


    @Query(
            value = """
        SELECT *
        FROM medicine m
        WHERE LOWER(m.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
        AND m.is_active = :active
        """,
            countQuery = """
        SELECT COUNT(*)
        FROM medicine m
        WHERE LOWER(m.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
        AND m.is_active = :active
        """,
            nativeQuery = true
    )
    Page<Medicine> findByNameContainingIgnoreCaseAndIsActive(
            @Param("keyword") String keyword,
            @Param("active") Boolean active,
            Pageable pageable
    );

}
