package com.fa.training.medreminder.repository.contract;

import com.fa.training.medreminder.entity.Account;
import com.fa.training.medreminder.repository.IGenericRepository;
import java.util.Optional;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface IAccountRepository extends IGenericRepository<Account, Long> {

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
}
