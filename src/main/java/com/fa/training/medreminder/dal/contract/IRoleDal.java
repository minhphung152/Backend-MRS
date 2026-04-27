package com.fa.training.medreminder.dal.contract;

import com.fa.training.medreminder.entity.Role;

import java.util.List;
import java.util.Optional;

public interface IRoleDal {

    Optional<Role> findById(Long id);

    List<Role> findAll();

    Role save(Role role);

    void deleteById(Long id);

    boolean existsByName(String name);

    Optional<Role> findByName(String name);
}
