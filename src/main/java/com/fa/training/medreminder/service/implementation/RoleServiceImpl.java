package com.fa.training.medreminder.service.implementation;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.dal.contract.IRoleDal;
import com.fa.training.medreminder.dto.role.RoleDto;
import com.fa.training.medreminder.entity.Role;
import com.fa.training.medreminder.exception.DuplicateResourceException;
import com.fa.training.medreminder.exception.ResourceNotFoundException;
import com.fa.training.medreminder.mapper.RoleMapper;
import com.fa.training.medreminder.service.contract.IRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements IRoleService {

    private final IRoleDal roleDal;
    private final RoleMapper roleMapper;

    @Override
    public ApiResponse<List<RoleDto>> findAll() {
        List<RoleDto> roles = roleDal.findAll().stream().map(roleMapper::toDto).toList();
        return ApiResponse.success(roles);
    }

    @Override
    public ApiResponse<RoleDto> findById(Long id) {
        Role role = roleDal.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with id: " + id));
        return ApiResponse.success(roleMapper.toDto(role));
    }

    @Override
    public RoleDto create(RoleDto roleDto) {
        if (roleDal.existsByName(roleDto.getName())) {
            throw new DuplicateResourceException("Role already exists with name: " + roleDto.getName());
        }
        Role role = roleMapper.toEntity(roleDto);
        return roleMapper.toDto(roleDal.save(role));
    }

    @Override
    public RoleDto update(Long id, RoleDto roleDto) {
        Role role = roleDal.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with id: " + id));
        role.setName(roleDto.getName());
        return roleMapper.toDto(roleDal.save(role));
    }

    @Override
    public void delete(Long id) {
        roleDal.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with id: " + id));
        roleDal.deleteById(id);
    }
}
