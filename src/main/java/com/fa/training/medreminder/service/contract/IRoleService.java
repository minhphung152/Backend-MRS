package com.fa.training.medreminder.service.contract;

import com.fa.training.medreminder.dto.role.RoleDto;

import java.util.List;

public interface IRoleService {

    List<RoleDto> findAll();

    RoleDto findById(Long id);

    RoleDto create(RoleDto roleDto);

    RoleDto update(Long id, RoleDto roleDto);

    void delete(Long id);
}
