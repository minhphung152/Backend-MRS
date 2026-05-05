package com.fa.training.medreminder.dto.medicine;

import com.google.gson.annotations.SerializedName;

public class ApiResponse {
    @SerializedName("result")
    private ApiResult result;

    public ApiResult getResult() {
        return result;
    }
}
