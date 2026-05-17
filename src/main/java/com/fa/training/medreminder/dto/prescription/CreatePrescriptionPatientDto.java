package com.fa.training.medreminder.dto.prescription;

import com.fa.training.medreminder.entity.enums.FrequencyType;
import com.fa.training.medreminder.entity.enums.MealContext;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
public class CreatePrescriptionPatientDto {

    private String name;

    private LocalDate issueDate;

    private Integer duration;

    private String note;

    private List<AddMedicineItemDto> items;




}
