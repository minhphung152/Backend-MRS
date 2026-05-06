package com.fa.training.medreminder.controller;


import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.common.PagedResponse;
import com.fa.training.medreminder.dto.medicine.MedicineResponse;
import com.fa.training.medreminder.dto.medicine.SyncResult;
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

    // sử dụng “batch + paging” để lấy dữ liệu từng phần, rồi thêm vào database 1 lượt
    @GetMapping("/getAllMedicineFromApi")
    public List<MedicineResponse> getAllMedicineFromApi() throws Exception {
        return medicineService.getAllMedicinesFromApi();
    }

    @GetMapping("/syncMedicinesFromApi")
    public ApiResponse<SyncResult> syncMedicinesFromApi() throws Exception {
        return ApiResponse.success(
                "Sync medicines successfully",
                medicineService.syncMedicinesFromApi()
        );    }



    @GetMapping("/search")
    public PagedResponse<MedicineResponse> searchMedicines(
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "0") int size
    ) throws Exception {
        return medicineService.findByNameContainingIgnoreCase(name, page, size);
    }


}
