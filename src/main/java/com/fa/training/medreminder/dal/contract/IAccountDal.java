package com.fa.training.medreminder.dal.contract;

import com.fa.training.medreminder.entity.Account;

import java.util.List;
import java.util.Optional;

public interface IAccountDal {

    Optional<Account> findById(Long id);

    List<Account> findAll();

    Account save(Account account);

    void deleteById(Long id);

    Optional<Account> findByUsername(String username);

    Optional<Account> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}
