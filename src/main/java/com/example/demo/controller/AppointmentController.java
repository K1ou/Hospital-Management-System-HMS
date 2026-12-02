package com.example.demo.controller;

import com.example.demo.model.Appointment;
import com.example.demo.response.ApiResponse;
import com.example.demo.service.AppointmentService;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    /**
     * Create a new appointment
     */
    @PostMapping
    public ApiResponse<Appointment> createAppointment(@RequestBody Appointment appointment) {
        if (appointment.getPatientID() == null) {
            throw new IllegalArgumentException("patientID is required");
        }
        if (appointment.getDoctorID() == null) {
            throw new IllegalArgumentException("doctorID is required");
        }

        Appointment saved = appointmentService.createAppointment(appointment);
        return ApiResponse.success(saved);
    }

    /**
     * Get paginated appointments with filters
     */
    @GetMapping
    public ApiResponse<Page<Appointment>> getAppointments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long patientID,

            @RequestParam(required = false) Long doctorID,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false)


            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(required = false) Boolean hasDiagnosis
    ) {
        Page<Appointment> result = appointmentService.getAppointments(
                patientID,
                doctorID,
                dateFrom,
                dateTo,
                hasDiagnosis,
                page,
                size
        );
        return ApiResponse.success(result);
    }

    /**
     * Get appointment by ID
     */
    @GetMapping("/{id}")
    public ApiResponse<Appointment> getAppointmentById(@PathVariable Long id) {
        Appointment appointment = appointmentService.getAppointmentById(id);
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment not found with ID: " + id);
        }
        return ApiResponse.success(appointment);
    }

    /**
     * Update appointment
     */
    @PutMapping("/{id}")
    public ApiResponse<Appointment> updateAppointment(
            @PathVariable Long id,
            @RequestBody Appointment appointment
    ) {
        Appointment updated = appointmentService.updateAppointment(id, appointment);
        return ApiResponse.success(updated);
    }

    /**
     * Delete appointment logically
     */
    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteAppointment(@PathVariable Long id) {
        appointmentService.deleteAppointment(id);
        return ApiResponse.success("Appointment deleted successfully");
    }
}
