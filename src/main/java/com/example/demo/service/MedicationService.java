package com.example.demo.service;

import com.example.demo.model.Medication;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;

public interface MedicationService {

    Medication addMedication(Medication medication);

    Page<Medication> getMedications(
            String name,
            String vendor,
            Boolean expiredOnly,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            int page,
            int size
    );

    Medication getMedicationById(Long id);

    Medication updateMedication(Long id, Medication newData);

    void deleteMedication(Long id);
}
