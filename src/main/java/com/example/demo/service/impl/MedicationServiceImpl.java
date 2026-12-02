package com.example.demo.service.impl;

import com.example.demo.model.Medication;
import com.example.demo.repository.MedicationRepository;
import com.example.demo.service.MedicationService;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class MedicationServiceImpl implements MedicationService {

    private final MedicationRepository medicationRepository;

    public MedicationServiceImpl(MedicationRepository medicationRepository) {
        this.medicationRepository = medicationRepository;
    }

    @Override
    public Medication addMedication(Medication medication) {
        if (medication.getName() == null || medication.getName().trim().isEmpty()) {

            throw new IllegalArgumentException("Medication name cannot be empty");
        }

        LocalDateTime now = LocalDateTime.now();
        medication.setDelStatus(0);
        medication.setCreateTime(now);
        medication.setUpdateTime(now);

        return medicationRepository.save(medication);
    }

    @Override
    public Page<Medication> getMedications(
            String name,
            String vendor,
            Boolean expiredOnly,

            BigDecimal minPrice,
            BigDecimal maxPrice,
            int page,
            int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));

        Specification<Medication> spec = (root, query, cb) -> {



            List<Predicate> predicates = new ArrayList<>();

            predicates.add(cb.equal(root.get("delStatus"), 0));

            if (name != null && !name.trim().isEmpty()) {
                predicates.add(
                        cb.like(
                                cb.lower(root.get("name")),
                                "%" + name.trim().toLowerCase() + "%"
                        )
                );
            }




            if (vendor != null && !vendor.trim().isEmpty()) {
                predicates.add(
                        cb.like(
                                cb.lower(root.get("vendor")),
                                "%" + vendor.trim().toLowerCase() + "%"
                        )
                );
            }

            if (expiredOnly != null && Boolean.TRUE.equals(expiredOnly)) {
                LocalDate today = LocalDate.now();
                predicates.add(cb.isNotNull(root.get("expirationDate")));
                predicates.add(cb.lessThan(root.get("expirationDate"), today));
            }

            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            }

            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return medicationRepository.findAll(spec, pageable);
    }

    @Override
    public Medication getMedicationById(Long id) {
        return medicationRepository.findById(id)
                .filter(m -> m.getDelStatus() != null && m.getDelStatus() == 0)
                .orElse(null);
    }

    @Override
    public Medication updateMedication(Long id, Medication newData) {
        Medication existing = medicationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Medication not found with ID: " + id));

        if (existing.getDelStatus() != null && existing.getDelStatus() == 1) {
            throw new IllegalArgumentException("Medication not found with ID: " + id);
        }

        if (newData.getName() != null) {
            existing.setName(newData.getName());
        }
        if (newData.getExpirationDate() != null) {
            existing.setExpirationDate(newData.getExpirationDate());
        }
        if (newData.getVendor() != null) {
            existing.setVendor(newData.getVendor());
        }
        if (newData.getPrice() != null) {
            existing.setPrice(newData.getPrice());
        }

        existing.setUpdateTime(LocalDateTime.now());
        return medicationRepository.save(existing);
    }

    @Override
    public void deleteMedication(Long id) {
        Medication existing = medicationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Medication not found with ID: " + id));

        if (existing.getDelStatus() != null && existing.getDelStatus() == 1) {
            throw new IllegalArgumentException("Medication not found with ID: " + id);
        }

        existing.setDelStatus(1);
        existing.setUpdateTime(LocalDateTime.now());
        medicationRepository.save(existing);
    }
}
