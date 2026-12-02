package com.example.demo.service;

import com.example.demo.model.Doctor;
import org.springframework.data.domain.Page;

public interface DoctorService {

    Doctor addDoctor(Doctor doctor);

    Page<Doctor> getDoctors(
            int page,
            int size,
            Long departmentID,
            String name,
            String gender,
            String specialization
    );

    Doctor getDoctorById(Long id);

    Doctor updateDoctor(Long id, Doctor doctor);

    void deleteDoctor(Long id);
}
