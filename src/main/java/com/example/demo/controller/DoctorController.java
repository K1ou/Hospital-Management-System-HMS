package com.example.demo.controller;

import com.example.demo.model.Doctor;
import com.example.demo.response.ApiResponse;
import com.example.demo.service.DoctorService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/doctors")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }


    @PostMapping
    public ApiResponse<Doctor> addDoctor(@RequestBody Doctor doctor) {
        if (doctor.getName() == null || doctor.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Doctor name cannot be empty");
        }

        Doctor saved = doctorService.addDoctor(doctor);
        return ApiResponse.success(saved);
    }


    @GetMapping
    public ApiResponse<Page<Doctor>> getDoctors(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "departmentID", required = false) Long departmentID,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "gender", required = false) String gender,
            @RequestParam(value = "specialization", required = false) String specialization
    ) {
        Page<Doctor> doctors = doctorService.getDoctors(page, size, departmentID, name, gender, specialization);
        return ApiResponse.success(doctors);
    }


    @GetMapping("/{id}")
    public ApiResponse<Doctor> getDoctorById(@PathVariable Long id) {
        Doctor doctor = doctorService.getDoctorById(id);
        return ApiResponse.success(doctor);
    }



    @PutMapping("/{id}")
    public ApiResponse<Doctor> updateDoctor(@PathVariable Long id, @RequestBody Doctor doctor) {
        Doctor updated = doctorService.updateDoctor(id, doctor);
        return ApiResponse.success(updated);
    }



    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteDoctor(@PathVariable Long id) {
        doctorService.deleteDoctor(id);
        return ApiResponse.success("Doctor deleted successfully");
    }
}
