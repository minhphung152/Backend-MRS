package com.fa.training.medreminder.dto.medicine;

import com.google.gson.annotations.SerializedName;
import lombok.Builder;

@Builder
public class BasicMedicineInfo {
    @SerializedName("hoatChatChinh")
    private String activeIngredient;

    @SerializedName("hamLuong")
    private String strength;

    @SerializedName("dangBaoChe")
    private String dosageForm;

    @SerializedName("dongGoi")
    private String pack;

    public String getActiveIngredient() {
        return activeIngredient;
    }

    public void setActiveIngredient(String activeIngredient) {
        this.activeIngredient = activeIngredient;
    }

    public String getStrength() {
        return strength;
    }

    public void setStrength(String strength) {
        this.strength = strength;
    }

    public String getDosageForm() {
        return dosageForm;
    }

    public void setDosageForm(String dosageForm) {
        this.dosageForm = dosageForm;
    }

    public String getPack() {
        return pack;
    }

    public void setPack(String pack) {
        this.pack = pack;
    }
}
