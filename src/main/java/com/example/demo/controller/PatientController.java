package com.example.demo.controller;

import com.example.demo.model.Patient;
import com.example.demo.response.ApiResponse;
import com.example.demo.service.PatientService;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }


    @PostMapping
    public ApiResponse<Patient> addPatient(@RequestBody Patient patient) {
        if (patient.getName() == null || patient.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Patient name cannot be empty");
        }

        Patient saved = patientService.addPatient(patient);
        return ApiResponse.success(saved);
    }

    @GetMapping
    public ApiResponse<Page<Patient>> getPatients(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long doctorID,
            @RequestParam(required = false)


            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate admissionFrom,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate admissionTo,
            @RequestParam(required = false) String gender
    ) {
        Page<Patient> result = patientService.getPatients(
                name,
                doctorID,
                admissionFrom,
                admissionTo,
                gender,
                page,
                size
        );

        return ApiResponse.success(result);
    }


    @GetMapping("/{id}")
    public ApiResponse<Patient> getPatientById(@PathVariable Long id) {
        Patient patient = patientService.getPatientById(id);
        if (patient == null) {
            throw new IllegalArgumentException("Patient not found with ID: " + id);
        }
        return ApiResponse.success(patient);
    }


    @PutMapping("/{id}")
    public ApiResponse<Patient> updatePatient(
            @PathVariable Long id,
            @RequestBody Patient patient
    ) {
        Patient updated = patientService.updatePatient(id, patient);
        return ApiResponse.success(updated);
    }



    @DeleteMapping("/{id}")
    public ApiResponse<String> deletePatient(@PathVariable Long id) {
        patientService.deletePatient(id);
        return ApiResponse.success("Patient deleted successfully");
    }
}
