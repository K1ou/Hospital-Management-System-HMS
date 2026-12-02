package com.example.demo.service.impl;

import com.example.demo.model.Appointment;
import com.example.demo.model.Diagnosis;
import com.example.demo.model.Doctor;
import com.example.demo.model.Patient;
import com.example.demo.repository.AppointmentRepository;
import com.example.demo.repository.DiagnosisRepository;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.PatientRepository;
import com.example.demo.service.AppointmentService;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final DiagnosisRepository diagnosisRepository;

    public AppointmentServiceImpl(AppointmentRepository appointmentRepository,
                                  PatientRepository patientRepository,
                                  DoctorRepository doctorRepository,
                                  DiagnosisRepository diagnosisRepository) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.diagnosisRepository = diagnosisRepository;
    }

    @Override
    public Appointment createAppointment(Appointment appointment) {
        if (appointment.getPatientID() == null) {
            throw new IllegalArgumentException("patientID is required");
        }
        if (appointment.getDoctorID() == null) {
            throw new IllegalArgumentException("doctorID is required");
        }

        validateActivePatient(appointment.getPatientID());
        validateActiveDoctor(appointment.getDoctorID());

        if (appointment.getDiagnosisID() != null) {
            validateActiveDiagnosis(appointment.getDiagnosisID());
        }

        if (appointment.getAppointmentDate() == null) {
            appointment.setAppointmentDate(LocalDateTime.now());
        }

        appointment.setDelStatus(0);
        appointment.setCreateTime(LocalDateTime.now());
        appointment.setUpdateTime(LocalDateTime.now());

        return appointmentRepository.save(appointment);
    }

    @Override
    public Page<Appointment> getAppointments(
            Long patientID,
            Long doctorID,
            LocalDate dateFrom,
            LocalDate dateTo,
            Boolean hasDiagnosis,
            int page,
            int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "appointmentDate"));

        Specification<Appointment> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(cb.equal(root.get("delStatus"), 0));

            if (patientID != null) {
                predicates.add(cb.equal(root.get("patientID"), patientID));
            }

            if (doctorID != null) {
                predicates.add(cb.equal(root.get("doctorID"), doctorID));
            }

            if (dateFrom != null) {
                LocalDateTime from = dateFrom.atStartOfDay();
                predicates.add(cb.greaterThanOrEqualTo(root.get("appointmentDate"), from));
            }

            if (dateTo != null) {
                LocalDateTime toExclusive = dateTo.plusDays(1).atStartOfDay();
                predicates.add(cb.lessThan(root.get("appointmentDate"), toExclusive));
            }

            if (hasDiagnosis != null) {
                if (hasDiagnosis) {
                    predicates.add(cb.isNotNull(root.get("diagnosisID")));
                } else {
                    predicates.add(cb.isNull(root.get("diagnosisID")));
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return appointmentRepository.findAll(spec, pageable);
    }

    @Override
    public Appointment getAppointmentById(Long id) {
        return appointmentRepository.findById(id)
                .filter(a -> a.getDelStatus() != null && a.getDelStatus() == 0)
                .orElse(null);
    }

    @Override
    public Appointment updateAppointment(Long id, Appointment newData) {
        Appointment existing = appointmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found with ID: " + id));

        if (existing.getDelStatus() != null && existing.getDelStatus() == 1) {
            throw new IllegalArgumentException("Appointment not found with ID: " + id);
        }

        if (newData.getPatientID() != null) {
            validateActivePatient(newData.getPatientID());
            existing.setPatientID(newData.getPatientID());
        }

        if (newData.getDoctorID() != null) {
            validateActiveDoctor(newData.getDoctorID());
            existing.setDoctorID(newData.getDoctorID());
        }

        if (newData.getDiagnosisID() != null) {
            validateActiveDiagnosis(newData.getDiagnosisID());
            existing.setDiagnosisID(newData.getDiagnosisID());
        }

        if (newData.getBill() != null) {
            existing.setBill(newData.getBill());
        }

        if (newData.getAppointmentDate() != null) {
            existing.setAppointmentDate(newData.getAppointmentDate());
        }

        existing.setUpdateTime(LocalDateTime.now());
        return appointmentRepository.save(existing);
    }

    @Override
    public void deleteAppointment(Long id) {
        Appointment existing = appointmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found with ID: " + id));

        existing.setDelStatus(1);
        existing.setUpdateTime(LocalDateTime.now());
        appointmentRepository.save(existing);
    }

    private Patient validateActivePatient(Long patientId) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found with ID: " + patientId));

        if (patient.getDelStatus() != null && patient.getDelStatus() == 1) {
            throw new IllegalArgumentException("Patient not found with ID: " + patientId);
        }
        return patient;
    }

    private Doctor validateActiveDoctor(Long doctorId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found with ID: " + doctorId));

        if (doctor.getDelStatus() != null && doctor.getDelStatus() == 1) {
            throw new IllegalArgumentException("Doctor not found with ID: " + doctorId);
        }
        return doctor;
    }

    private Diagnosis validateActiveDiagnosis(Long diagnosisId) {
        Diagnosis diagnosis = diagnosisRepository.findById(diagnosisId)
                .orElseThrow(() -> new IllegalArgumentException("Diagnosis not found with ID: " + diagnosisId));

        if (diagnosis.getDelStatus() != null && diagnosis.getDelStatus() == 1) {
            throw new IllegalArgumentException("Diagnosis not found with ID: " + diagnosisId);
        }
        return diagnosis;
    }
}
