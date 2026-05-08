package com.fa.training.medreminder.dto.medicine;

import com.google.gson.annotations.SerializedName;
import lombok.Builder;

@Builder
public class MedicineApiResponse {

    @SerializedName("tenThuoc")
    private String name;

    @SerializedName("id")
    private Long davId;

    @SerializedName("thongTinThuocCoBan")
    private BasicMedicineInfo basicMedicineInfo;

    private boolean isActive;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getDavId() {
        return davId;
    }

    public void setDavId(Long davId) {
        this.davId = davId;
    }

    public BasicMedicineInfo getBasicMedicineInfo() {
        return basicMedicineInfo;
    }

    public void setBasicDrugInfo(BasicMedicineInfo basicDrugInfo) {
        this.basicMedicineInfo = basicDrugInfo;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }
}
