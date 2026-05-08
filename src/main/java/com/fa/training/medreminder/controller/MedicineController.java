package com.fa.training.medreminder.controller;


import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.common.PagedResponse;
import com.fa.training.medreminder.dto.medicine.MedicineApiResponse;
import com.fa.training.medreminder.service.contract.IMedicineService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/medicines")
@RequiredArgsConstructor
@Tag(name = "Medicines", description = "Medicines management")
public class MedicineController {

    private final IMedicineService medicineService;

    @GetMapping("/get-all-medicine-from-api")
    public ApiResponse<String> getAllMedicineFromApi() throws Exception {
        return medicineService.getAllMedicinesFromApi();
    }

    @GetMapping("/set-active-medicine")
    public ApiResponse<String> setActiveMedicine(
            @RequestParam Long id
    ) throws Exception {
        return medicineService.setActiveMedicine(id);
    }


    @GetMapping("/search")
    public PagedResponse<MedicineApiResponse> searchMedicines(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return medicineService.findByNameContainingIgnoreCase(
                name,
                active,
                page,
                size
        );
    }

    @GetMapping
    public PagedResponse<MedicineApiResponse> getAll(@RequestParam(defaultValue = "0") int page,
                                                     @RequestParam(defaultValue = "10") int size,
                                                     @RequestParam(required = false) Boolean active
    ) {
        return medicineService.findAll(page, size, active);
    }
}
