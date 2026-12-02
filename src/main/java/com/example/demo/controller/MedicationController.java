package com.example.demo.controller;

import com.example.demo.model.Medication;
import com.example.demo.response.ApiResponse;
import com.example.demo.service.MedicationService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/medications")
public class MedicationController {

    private final MedicationService medicationService;

    public MedicationController(MedicationService medicationService) {
        this.medicationService = medicationService;
    }

    /**
     * Create a new medication
     *
     *
     *
     */
    @PostMapping
    public ApiResponse<Medication> addMedication(@RequestBody Medication medication) {
        if (medication.getName() == null || medication.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Medication name cannot be empty");
        }

        Medication saved = medicationService.addMedication(medication);
        return ApiResponse.success(saved);
    }

    /**
     * Get paged medications with filters
     */
    @GetMapping
    public ApiResponse<Page<Medication>> getMedications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String vendor,
            @RequestParam(required = false) Boolean expiredOnly,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice
    ) {
        Page<Medication> result = medicationService.getMedications(
                name,
                vendor,
                expiredOnly,
                minPrice,
                maxPrice,
                page,
                size
        );
        return ApiResponse.success(result);
    }



    /**
     * Get medication by id
     */
    @GetMapping("/{id}")
    public ApiResponse<Medication> getMedicationById(@PathVariable Long id) {
        Medication medication = medicationService.getMedicationById(id);
        if (medication == null) {
            throw new IllegalArgumentException("Medication not found with ID: " + id);
        }
        return ApiResponse.success(medication);
    }

    /**
     * Update medication
     */
    @PutMapping("/{id}")
    public ApiResponse<Medication> updateMedication(
            @PathVariable Long id,
            @RequestBody Medication medication
    ) {
        Medication updated = medicationService.updateMedication(id, medication);
        return ApiResponse.success(updated);
    }




    /**
     * Delete medication logically
     */
    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteMedication(@PathVariable Long id) {
        medicationService.deleteMedication(id);
        return ApiResponse.success("Medication deleted successfully");
    }
}
