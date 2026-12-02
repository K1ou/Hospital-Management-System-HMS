package com.example.demo.service.impl;

import com.example.demo.model.Doctor;
import com.example.demo.model.Patient;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.PatientRepository;
import com.example.demo.service.PatientService;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;


    public PatientServiceImpl(PatientRepository patientRepository,
                              DoctorRepository doctorRepository) {
        this.patientRepository = patientRepository;

        this.doctorRepository = doctorRepository;
    }

    @Override
    public Patient addPatient(Patient patient) {
        if (patient.getDoctorID() != null) {

            validateDoctor(patient.getDoctorID());
        }

        patient.setDelStatus(0);
        patient.setCreateTime(LocalDateTime.now());

        patient.setUpdateTime(LocalDateTime.now());

        return patientRepository.save(patient);
    }

    @Override
    public Page<Patient> getPatients(
            String name,
            Long doctorId,
            LocalDate admissionFrom,
            LocalDate admissionTo,
            String gender,
            int page,
            int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));

        Specification<Patient> spec = (root, query, cb) -> {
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

            if (doctorId != null) {
                predicates.add(cb.equal(root.get("doctorID"), doctorId));
            }

            if (gender != null && !gender.trim().isEmpty()) {
                predicates.add(cb.equal(root.get("gender"), gender));
            }

            if (admissionFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("admissionDate"), admissionFrom));
            }

            if (admissionTo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("admissionDate"), admissionTo));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return patientRepository.findAll(spec, pageable);
    }

    @Override
    public Patient getPatientById(Long id) {
        return patientRepository.findById(id)
                .filter(p -> p.getDelStatus() != null && p.getDelStatus() == 0)
                .orElse(null);
    }

    @Override
    public Patient updatePatient(Long id, Patient newData) {
        Patient existing = patientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found with ID: " + id));

        if (newData.getName() != null) {
            existing.setName(newData.getName());
        }
        if (newData.getBirth() != null) {
            existing.setBirth(newData.getBirth());
        }
        if (newData.getGender() != null) {
            existing.setGender(newData.getGender());
        }
        if (newData.getPhoneNumber() != null) {
            existing.setPhoneNumber(newData.getPhoneNumber());
        }
        if (newData.getAdmissionDate() != null) {
            existing.setAdmissionDate(newData.getAdmissionDate());
        }
        if (newData.getDoctorID() != null) {
            validateDoctor(newData.getDoctorID());
            existing.setDoctorID(newData.getDoctorID());
        }

        existing.setUpdateTime(LocalDateTime.now());
        return patientRepository.save(existing);
    }

    @Override
    public void deletePatient(Long id) {
        Patient existing = patientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found with ID: " + id));

        existing.setDelStatus(1);
        existing.setUpdateTime(LocalDateTime.now());
        patientRepository.save(existing);
    }

    private void validateDoctor(Long doctorId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found with ID: " + doctorId));

        if (doctor.getDelStatus() != null && doctor.getDelStatus() == 1) {
            throw new IllegalArgumentException("Doctor not found with ID: " + doctorId);
        }
    }
}
