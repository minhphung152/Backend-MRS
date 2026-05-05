package com.fa.training.medreminder.dto.medicine;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ApiResult {
    @SerializedName("items")
    private List<MedicineResponse> items;

    public void setItems(List<MedicineResponse> items) {
        this.items = items;
    }

    public List<MedicineResponse> getItems() {
        return items;
    }
}
