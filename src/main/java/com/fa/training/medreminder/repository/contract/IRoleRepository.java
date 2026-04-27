package com.fa.training.medreminder.repository.contract;

import com.fa.training.medreminder.entity.Role;
import com.fa.training.medreminder.repository.IGenericRepository;

import java.util.Optional;

public interface IRoleRepository extends IGenericRepository<Role, Long> {

    Optional<Role> findByName(String name);
}
