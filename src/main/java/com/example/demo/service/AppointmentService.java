package com.example.demo.service;

import com.example.demo.model.Appointment;
import org.springframework.data.domain.Page;

import java.time.LocalDate;

public interface AppointmentService {

    Appointment createAppointment(Appointment appointment);

    Page<Appointment> getAppointments(
            Long patientID,
            Long doctorID,
            LocalDate dateFrom,
            LocalDate dateTo,
            Boolean hasDiagnosis,
            int page,
            int size
    );

    Appointment getAppointmentById(Long id);

    Appointment updateAppointment(Long id, Appointment newData);

    void deleteAppointment(Long id);
}
