package com.example.demo.service.impl;

import com.example.demo.model.Diagnosis;
import com.example.demo.model.Medication;
import com.example.demo.repository.DiagnosisRepository;
import com.example.demo.repository.MedicationRepository;
import com.example.demo.service.DiagnosisService;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class DiagnosisServiceImpl implements DiagnosisService {

    private final DiagnosisRepository diagnosisRepository;
    private final MedicationRepository medicationRepository;


    public DiagnosisServiceImpl(
            DiagnosisRepository diagnosisRepository,
            MedicationRepository medicationRepository
    ) {

        this.diagnosisRepository = diagnosisRepository;
        this.medicationRepository = medicationRepository;
    }

    @Override

    public Diagnosis createDiagnosis(Diagnosis diagnosis) {
        boolean hasDiagnosisText = diagnosis.getDiagnosisText() != null &&
                !diagnosis.getDiagnosisText().trim().isEmpty();
        boolean hasMedicationText = diagnosis.getMedication() != null &&
                !diagnosis.getMedication().trim().isEmpty();
        boolean hasMedicationId = diagnosis.getMedicationID() != null;

        if (!hasDiagnosisText && !hasMedicationText && !hasMedicationId) {
            throw new IllegalArgumentException("Diagnosis content cannot be empty");
        }

        if (hasMedicationId) {
            validateMedication(diagnosis.getMedicationID());
        }

        diagnosis.setDelStatus(0);
        diagnosis.setCreateTime(LocalDateTime.now());
        diagnosis.setUpdateTime(LocalDateTime.now());

        return diagnosisRepository.save(diagnosis);
    }


    @Override
    public Page<Diagnosis> getDiagnoses(String keyword, String medication, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));

        Specification<Diagnosis> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(cb.equal(root.get("delStatus"), 0));

            if (keyword != null && !keyword.trim().isEmpty()) {
                String kw = "%" + keyword.trim().toLowerCase() + "%";

                Predicate inText = cb.like(cb.lower(root.get("diagnosisText")), kw);
                Predicate inPrescription = cb.like(cb.lower(root.get("prescription")), kw);
                predicates.add(cb.or(inText, inPrescription));
            }

            if (medication != null && !medication.trim().isEmpty()) {
                String kw = "%" + medication.trim().toLowerCase() + "%";

                predicates.add(cb.like(cb.lower(root.get("medication")), kw));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return diagnosisRepository.findAll(spec, pageable);
    }



    @Override
    public Diagnosis getDiagnosisById(Long id) {
        return diagnosisRepository.findById(id)
                .filter(d -> d.getDelStatus() != null && d.getDelStatus() == 0)
                .orElse(null);
    }

    @Override
    public Diagnosis updateDiagnosis(Long id, Diagnosis newData) {
        Diagnosis existing = diagnosisRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Diagnosis not found with ID: " + id));



        if (existing.getDelStatus() != null && existing.getDelStatus() == 1) {
            throw new IllegalArgumentException("Diagnosis not found with ID: " + id);
        }

        if (newData.getDiagnosisText() != null) {
            existing.setDiagnosisText(newData.getDiagnosisText());
        }
        if (newData.getMedication() != null) {
            existing.setMedication(newData.getMedication());
        }


        if (newData.getMedicationID() != null) {
            validateMedication(newData.getMedicationID());
            existing.setMedicationID(newData.getMedicationID());
        }
        if (newData.getQuantity() != null) {
            existing.setQuantity(newData.getQuantity());
        }

        if (newData.getPrescription() != null) {
            existing.setPrescription(newData.getPrescription());
        }

        existing.setUpdateTime(LocalDateTime.now());
        return diagnosisRepository.save(existing);
    }

    @Override
    public void deleteDiagnosis(Long id) {
        Diagnosis existing = diagnosisRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Diagnosis not found with ID: " + id));

        existing.setDelStatus(1);
        existing.setUpdateTime(LocalDateTime.now());
        diagnosisRepository.save(existing);
    }

    private void validateMedication(Long medicationId) {
        Medication medication = medicationRepository.findById(medicationId)
                .orElseThrow(() -> new IllegalArgumentException("Medication not found with ID: " + medicationId));

        if (medication.getDelStatus() != null && medication.getDelStatus() == 1) {
            throw new IllegalArgumentException("Medication not found with ID: " + medicationId);
        }
    }
}
