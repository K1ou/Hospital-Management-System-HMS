package com.example.demo.controller;

import com.example.demo.model.Diagnosis;
import com.example.demo.response.ApiResponse;
import com.example.demo.service.DiagnosisService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/diagnoses")
public class DiagnosisController {

    private final DiagnosisService diagnosisService;

    public DiagnosisController(DiagnosisService diagnosisService) {
        this.diagnosisService = diagnosisService;
    }



    /**
     * Create a new diagnosis
     */
    @PostMapping
    public ApiResponse<Diagnosis> createDiagnosis(@RequestBody Diagnosis diagnosis) {
        boolean hasDiagnosisText = diagnosis.getDiagnosisText() != null &&
                !diagnosis.getDiagnosisText().trim().isEmpty();

        boolean hasMedication = diagnosis.getMedication() != null &&
                !diagnosis.getMedication().trim().isEmpty();

        if (!hasDiagnosisText && !hasMedication) {
            throw new IllegalArgumentException("Diagnosis content cannot be empty");
        }

        Diagnosis saved = diagnosisService.createDiagnosis(diagnosis);
        return ApiResponse.success(saved);
    }

    /**
     * Get paginated diagnoses with filters
     */
    @GetMapping
    public ApiResponse<Page<Diagnosis>> getDiagnoses(
            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String medication
    ) {
        Page<Diagnosis> result = diagnosisService.getDiagnoses(keyword, medication, page, size);
        return ApiResponse.success(result);
    }




    /**
     * Get diagnosis by ID
     */
    @GetMapping("/{id}")
    public ApiResponse<Diagnosis> getDiagnosisById(@PathVariable Long id) {
        Diagnosis diagnosis = diagnosisService.getDiagnosisById(id);
        if (diagnosis == null) {

            throw new IllegalArgumentException("Diagnosis not found with ID: " + id);
        }
        return ApiResponse.success(diagnosis);
    }

    /**
     * Update diagnosis
     */
    @PutMapping("/{id}")
    public ApiResponse<Diagnosis> updateDiagnosis(
            @PathVariable Long id,
            @RequestBody Diagnosis diagnosis
    ) {
        Diagnosis updated = diagnosisService.updateDiagnosis(id, diagnosis);
        return ApiResponse.success(updated);
    }

    /**
     * Delete diagnosis logically
     */
    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteDiagnosis(@PathVariable Long id) {
        diagnosisService.deleteDiagnosis(id);
        return ApiResponse.success("Diagnosis deleted successfully");
    }
}
