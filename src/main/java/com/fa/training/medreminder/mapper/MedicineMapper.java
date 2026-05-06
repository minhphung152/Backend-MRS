package com.fa.training.medreminder.mapper;

import com.fa.training.medreminder.dto.medicine.BasicMedicineInfo;
import com.fa.training.medreminder.dto.medicine.MedicineResponse;
import com.fa.training.medreminder.entity.Medicine;

import java.util.Objects;

public class MedicineMapper {

    public static Medicine toEntity(MedicineResponse response) {
        BasicMedicineInfo info  = response.getBasicMedicineInfo();

        return Medicine.builder()
                .name(response.getName())
                .davId(response.getDavId())
                .activeIngredient(info != null ? info.getActiveIngredient() : null)
                .strength(info != null ? info.getStrength() : null)
                .dosageForm(info != null ? info.getDosageForm() : null)
                .pack(info != null ? info.getPack() : null)
                .build();
    }

    public static MedicineResponse toDTO(Medicine entity) {
        if (entity == null) return null;

        BasicMedicineInfo info = BasicMedicineInfo.builder()
                .activeIngredient(entity.getActiveIngredient())
                .strength(entity.getStrength())
                .dosageForm(entity.getDosageForm())
                .pack(entity.getPack())
                .build();

        return MedicineResponse.builder()
                .davId(entity.getDavId())
                .name(entity.getName())
                .basicMedicineInfo(info)
                .isActive(entity.isActive())
                .build();
    }

    public static boolean updateEntity(Medicine medicine, MedicineResponse response) {
        boolean changed = false;

        BasicMedicineInfo info = response.getBasicMedicineInfo();

        String newName = response.getName();
        String newActiveIngredient = info != null ? info.getActiveIngredient() : null;
        String newStrength = info != null ? info.getStrength() : null;
        String newDosageForm = info != null ? info.getDosageForm() : null;
        String newPackaging = info != null ? info.getPack() : null;

        if (!Objects.equals(medicine.getName(), newName)) {
            medicine.setName(newName);
            changed = true;
        }

        if (!Objects.equals(medicine.getActiveIngredient(), newActiveIngredient)) {
            medicine.setActiveIngredient(newActiveIngredient);
            changed = true;
        }

        if (!Objects.equals(medicine.getStrength(), newStrength)) {
            medicine.setStrength(newStrength);
            changed = true;
        }

        if (!Objects.equals(medicine.getDosageForm(), newDosageForm)) {
            medicine.setDosageForm(newDosageForm);
            changed = true;
        }

        if (!Objects.equals(medicine.getPack(), newPackaging)) {
            medicine.setPack(newPackaging);
            changed = true;
        }

        return changed;
    }

}
