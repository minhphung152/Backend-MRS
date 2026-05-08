package com.fa.training.medreminder.service.implementation;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.common.PagedResponse;
import com.fa.training.medreminder.dto.medicine.ApiResponseMedicine;
import com.fa.training.medreminder.dto.medicine.MedicineApiResponse;
import com.fa.training.medreminder.entity.Medicine;
import com.fa.training.medreminder.mapper.MedicineMapper;
import com.fa.training.medreminder.repository.contract.IMedicineRepository;
import com.fa.training.medreminder.service.contract.IMedicineService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MedicineServiceImpl implements IMedicineService {

    @Value("${medicine.api.url}")
    private String API_URL;

    @Value("${medicine.api.xsrf-token}")
    private String XSRF_TOKEN;

    private static final HttpClient client = HttpClient.newHttpClient();
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    private final IMedicineRepository medicineRepository;

    @Autowired
    private MedicineMapper medicineMapper;

    @Transactional
    @Override
    public ApiResponse<String> getAllMedicinesFromApi() throws Exception {

        int skipCount = 0;
        int maxResultCount = 500;

        List<MedicineApiResponse> page = getMedicinePage(skipCount, maxResultCount);

        if (page == null || page.isEmpty()) {
            return ApiResponse.error("Get all medicines from API public failed");
        }

        List<Long> apiDavIds = page.stream()
                .map(MedicineApiResponse::getDavId)
                .filter(Objects::nonNull)
                .toList();

        List<Medicine> existingMedicines =
                medicineRepository.findByDavIdIn(apiDavIds);

        Map<Long, Medicine> existingMap = existingMedicines.stream()
                .collect(Collectors.toMap(
                        Medicine::getDavId,
                        medicine -> medicine
                ));

        List<Medicine> medicinesToSave = new ArrayList<>();

        for (MedicineApiResponse apiMedicine : page) {

            Medicine apiEntity = MedicineMapper.toEntity(apiMedicine);

            if (apiEntity.getDavId() == null) {
                continue;
            }

            Medicine existingMedicine = existingMap.get(apiEntity.getDavId());

            if (existingMedicine == null) {
                apiEntity.setActive(true);
                medicinesToSave.add(apiEntity);
            } else {
                existingMedicine.setName(apiEntity.getName());
                existingMedicine.setActiveIngredient(apiEntity.getActiveIngredient());
                existingMedicine.setStrength(apiEntity.getStrength());
                existingMedicine.setDosageForm(apiEntity.getDosageForm());
                existingMedicine.setPack(apiEntity.getPack());
                existingMedicine.setActive(true);

                medicinesToSave.add(existingMedicine);
            }
        }

        medicineRepository.saveAll(medicinesToSave);

        return ApiResponse.success("Sync medicines success ");
    }

    @Override
    public ApiResponse<String> setActiveMedicine(Long id) throws Exception {

        Optional<Medicine> medicineOptional = medicineRepository.findByDavId(id);
        if (medicineOptional.isEmpty()) {
            return ApiResponse.error("Medicine not found");
        }

        Medicine medicine = medicineOptional.get();

        medicine.setActive(!medicine.isActive());

        medicineRepository.save(medicine);

        return ApiResponse.success("Set active medicine success: " + medicine.getName());
    }

    @Override
    public PagedResponse<MedicineApiResponse> findByNameContainingIgnoreCase(
            String keyword,
            Boolean active,
            int page,
            int size
    ) {

        Pageable pageable = PageRequest.of(page, size);

        Page<Medicine> medicinesPage;

        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();

        if (hasKeyword && active != null) {

            medicinesPage =
                    medicineRepository.findByNameContainingIgnoreCaseAndIsActive(
                            keyword,
                            active,
                            pageable
                    );

        } else if (hasKeyword) {

            medicinesPage =
                    medicineRepository.findByNameContainingIgnoreCase(
                            keyword,
                            pageable
                    );

        } else if (active != null) {

            medicinesPage =
                    medicineRepository.findByActive(
                            active,
                            pageable
                    );

        } else {

            medicinesPage = medicineRepository.findAll(pageable);
        }

        List<MedicineApiResponse> content = medicinesPage.getContent().stream()
                .map(MedicineMapper::toDTO)
                .toList();

        return PagedResponse.<MedicineApiResponse>builder()
                .content(content)
                .page(medicinesPage.getNumber())
                .size(medicinesPage.getSize())
                .totalElements(medicinesPage.getTotalElements())
                .totalPages(medicinesPage.getTotalPages())
                .last(medicinesPage.isLast())
                .build();
    }

    @Override
    public PagedResponse<MedicineApiResponse> findAll(int page, int size, Boolean active) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Medicine> medicines;

        if (active == null) {
            medicines = medicineRepository.findAll(pageable);
        } else {
            medicines = medicineRepository.findByActive(active, pageable);
            System.out.println();
        }

        List<MedicineApiResponse> content = medicines.getContent().stream()
                .map(MedicineMapper::toDTO)
                .toList();

        return PagedResponse.<MedicineApiResponse>builder()
                .content(content)
                .page(medicines.getNumber())
                .size(medicines.getSize())
                .totalElements(medicines.getTotalElements())
                .totalPages(medicines.getTotalPages())
                .last(medicines.isLast())
                .build();
    }


    private List<MedicineApiResponse> getMedicinePage(
            int skipCount,
            int maxResultCount
    ) throws Exception {

        String jsonBody = "{"
                + "\"filterText\": \"" + "" + "\","
                + "\"SoDangKyThuoc\": {},"
                + "\"skipCount\": " + skipCount + ","
                + "\"maxResultCount\": " + maxResultCount + ","
                + "\"sorting\": null"
                + "}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("Content-Type", "application/json")
                .header("X-XSRF-TOKEN", XSRF_TOKEN)
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println("Status Code: " + response.statusCode()
                + " | skipCount=" + skipCount);

        if (response.statusCode() != 200) {
            throw new RuntimeException("Call API failed: " + response.body());
        }

        ApiResponseMedicine apiResponse =
                gson.fromJson(response.body(), ApiResponseMedicine.class);

        if (apiResponse == null
                || apiResponse.getResult() == null
                || apiResponse.getResult().getItems() == null) {
            return List.of();
        }

        return apiResponse.getResult().getItems();
    }


}
