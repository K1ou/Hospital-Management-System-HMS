package com.example.demo.service;

import com.example.demo.model.Diagnosis;
import org.springframework.data.domain.Page;

public interface DiagnosisService {

    Diagnosis createDiagnosis(Diagnosis diagnosis);

    Page<Diagnosis> getDiagnoses(String keyword, String medication, int page, int size);

    Diagnosis getDiagnosisById(Long id);

    Diagnosis updateDiagnosis(Long id, Diagnosis newData);

    void deleteDiagnosis(Long id);
}
