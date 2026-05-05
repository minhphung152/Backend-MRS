package com.fa.training.medreminder.service.implementation;

import com.fa.training.medreminder.common.PagedResponse;
import com.fa.training.medreminder.dto.medicine.ApiResponse;
import com.fa.training.medreminder.dto.medicine.MedicineResponse;
import com.fa.training.medreminder.entity.Medicine;
import com.fa.training.medreminder.mapper.MedicineMapper;
import com.fa.training.medreminder.repository.contract.IMedicineRepository;
import com.fa.training.medreminder.repository.contract.IRoleRepository;
import com.fa.training.medreminder.service.contract.IMedicineService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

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

    @Override
    public List<MedicineResponse> getAllMedicinesFromApi() throws Exception {

        if(medicineRepository.count() > 0) {
            medicineRepository.deleteAll();
        }

        List<MedicineResponse> allMedicines = new ArrayList<>();

        int skipCount = 0;
        int maxResultCount = 100;

//        while (true) {
            List<MedicineResponse> page = getMedicinePage(skipCount, maxResultCount);

//            if (page == null || page.isEmpty()) {
//                break;
//            }

            List<Medicine> entities = page.stream()
                    .map(MedicineMapper::toEntity)
                    .toList();

            allMedicines.addAll(page);
            medicineRepository.saveAll(entities);

            System.out.println("Loaded: " + allMedicines.size());


//            if (page.size() < maxResultCount) {
//                break;
//            }

//            skipCount += maxResultCount;
//        }

        return allMedicines;
    }

    @Override
    public PagedResponse<MedicineResponse> findByNameContainingIgnoreCase(String keyword, int page, int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Medicine> medicinesPage;

        if (keyword == null || keyword.trim().isEmpty()) {
            medicinesPage = medicineRepository.findAll(pageable);
        } else {
            medicinesPage = medicineRepository.findByNameContainingIgnoreCase(keyword, pageable);
        }

        List<MedicineResponse> content = medicinesPage.getContent().stream()
                .map(MedicineMapper::toDTO)
                .toList();

        return PagedResponse.<MedicineResponse>builder()
                .content(content)
                .page(medicinesPage.getNumber())
                .size(medicinesPage.getSize())
                .totalElements(medicinesPage.getTotalElements())
                .totalPages(medicinesPage.getTotalPages())
                .last(medicinesPage.isLast())
                .build();
    }


    private List<MedicineResponse> getMedicinePage(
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

        ApiResponse apiResponse =
                gson.fromJson(response.body(), ApiResponse.class);

        if (apiResponse == null
                || apiResponse.getResult() == null
                || apiResponse.getResult().getItems() == null) {
            return List.of();
        }

        return apiResponse.getResult().getItems();
    }

}
