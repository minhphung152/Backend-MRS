package com.fa.training.medreminder.controller;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.dto.doctor.DoctorProfileResponseDto;
import com.fa.training.medreminder.dto.doctor.DoctorRequestDto;
import com.fa.training.medreminder.dto.doctor.DoctorResponseDto;
import com.fa.training.medreminder.service.contract.IDoctorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/doctor")
@RequiredArgsConstructor
@Tag(name = "Doctor", description = "Doctor management")
public class DoctorController {
    private final IDoctorService doctorService;

    @GetMapping
    public ApiResponse<List<DoctorResponseDto>> getAll(@RequestParam(required = false) String department) {
        if (department != null) {
            return doctorService.findByDepartment(department);
        }
        return doctorService.findAll();
    }

    @GetMapping("/{id}")
    public ApiResponse<DoctorResponseDto> getById(@PathVariable Long id) {
        return doctorService.findById(id);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Get my profile", description = "Returns full doctor profile including account info, resolved from JWT token.")
    public ApiResponse<DoctorProfileResponseDto> getMyProfile(Authentication authentication) {
        return doctorService.getMyProfile(authentication.getName());
    }

    @GetMapping("/account/{id}")
    public ApiResponse<DoctorResponseDto> getByAccountId(@PathVariable Long id) {
        return doctorService.findByAccountId(id);
    }

    @PostMapping
    public ApiResponse<DoctorResponseDto> create(@RequestBody DoctorRequestDto doctorDto) {
        return doctorService.create(doctorDto);
    }

    @PutMapping("/{id}")
    public ApiResponse<DoctorResponseDto> update(@PathVariable Long id, @RequestBody DoctorRequestDto doctorDto) {
        return doctorService.update(id, doctorDto);
    }
}
