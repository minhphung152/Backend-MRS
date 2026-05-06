package com.fa.training.medreminder.repository.contract;

import com.fa.training.medreminder.entity.Account;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface IAccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByUsername(String username);

    Optional<Account> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
    
    boolean existsByUsernameAndIdNot(String username, Long id);

    boolean existsByEmailAndIdNot(String email, Long id);

    @Transactional
    @Modifying
    @Query("UPDATE Account a SET a.active = :isActive WHERE a.id = :id")
    void updateAccountStatus(@Param("id") Long id, @Param("isActive") boolean isActive);

    @Query("SELECT a FROM Account a WHERE " +
       "(:roleId IS NULL OR a.role.id = :roleId) AND " +
       "(:keyword IS NULL OR :keyword = '' OR " +
       "LOWER(a.username) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
       "LOWER(a.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
       "LOWER(a.identityNumber) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Account> search(@Param("keyword") String keyword, 
                                @Param("roleId") Long roleId, 
                                Pageable pageable);

}
