package com.example.demo.service;

import com.example.demo.model.Patient;
import org.springframework.data.domain.Page;

import java.time.LocalDate;

public interface PatientService {

    Patient addPatient(Patient patient);

    Page<Patient> getPatients(
            String name,
            Long doctorId,
            LocalDate admissionFrom,
            LocalDate admissionTo,
            String gender,
            int page,
            int size
    );

    Patient getPatientById(Long id);

    Patient updatePatient(Long id, Patient newData);

    void deletePatient(Long id);
}
