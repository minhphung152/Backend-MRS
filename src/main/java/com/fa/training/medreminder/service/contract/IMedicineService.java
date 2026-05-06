package com.fa.training.medreminder.service.contract;

import com.fa.training.medreminder.common.PagedResponse;
import com.fa.training.medreminder.dto.medicine.MedicineResponse;
import com.fa.training.medreminder.dto.medicine.SyncResult;
import com.fa.training.medreminder.entity.Medicine;

import java.util.List;

public interface IMedicineService {
    List<MedicineResponse> getAllMedicinesFromApi() throws Exception;

    PagedResponse<MedicineResponse> findByNameContainingIgnoreCase(String keyword, int page, int size);

    SyncResult syncMedicinesFromApi() throws Exception;
}
