package com.fa.training.medreminder.mapper;

import com.fa.training.medreminder.dto.medicine.BasicMedicineInfo;
import com.fa.training.medreminder.dto.medicine.MedicineApiResponse;
import com.fa.training.medreminder.entity.Medicine;
import org.springframework.stereotype.Component;


@Component
public class MedicineMapper {

    public static Medicine toEntity(MedicineApiResponse response) {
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

    public static MedicineApiResponse toDTO(Medicine entity) {
        if (entity == null) return null;

        BasicMedicineInfo info = BasicMedicineInfo.builder()
                .activeIngredient(entity.getActiveIngredient())
                .strength(entity.getStrength())
                .dosageForm(entity.getDosageForm())
                .pack(entity.getPack())
                .build();

        return MedicineApiResponse.builder()
                .davId(entity.getDavId())
                .name(entity.getName())
                .basicMedicineInfo(info)
                .isActive(entity.isActive())
                .build();
    }


}
