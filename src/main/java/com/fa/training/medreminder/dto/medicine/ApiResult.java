package com.fa.training.medreminder.dto.medicine;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ApiResult {
    @SerializedName("items")
    private List<MedicineApiResponse> items;

    public void setItems(List<MedicineApiResponse> items) {
        this.items = items;
    }

    public List<MedicineApiResponse> getItems() {
        return items;
    }
}
