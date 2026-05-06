package com.fa.training.medreminder.dal.contract;

import com.fa.training.medreminder.entity.Account;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IAccountDal {

    Optional<Account> findById(Long id);

    List<Account> findAll();

    Account save(Account account);

    Page<Account> search(String keyword, Long roleId, Pageable pageable);

    Optional<Account> findByUsername(String username);

    Optional<Account> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
    
    boolean existsByUsernameAndIdNot(String username, Long id);

    boolean existsByEmailAndIdNot(String email, Long id);
    
    void updateAccountStatus(Long accountId, boolean status);
}
