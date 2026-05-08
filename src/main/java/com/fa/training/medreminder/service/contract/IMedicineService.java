package com.fa.training.medreminder.service.contract;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.common.PagedResponse;
import com.fa.training.medreminder.dto.medicine.MedicineApiResponse;

import java.util.List;

public interface IMedicineService {
    ApiResponse<String> getAllMedicinesFromApi() throws Exception;

    ApiResponse<String> setActiveMedicine(Long id) throws Exception;

    PagedResponse<MedicineApiResponse> findByNameContainingIgnoreCase(
            String keyword,
            Boolean active,
            int page,
            int size
    );

    PagedResponse<MedicineApiResponse> findAll(int page, int size, Boolean active);

}
