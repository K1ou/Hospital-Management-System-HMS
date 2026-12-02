package com.example.demo.service.impl;

import com.example.demo.model.Department;
import com.example.demo.model.Doctor;
import com.example.demo.repository.DepartmentRepository;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.service.DoctorService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
public class DoctorServiceImpl implements DoctorService {

    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;

    public DoctorServiceImpl(DoctorRepository doctorRepository,
                             DepartmentRepository departmentRepository) {
        this.doctorRepository = doctorRepository;
        this.departmentRepository = departmentRepository;
    }

    @Override
    public Doctor addDoctor(Doctor doctor) {
        if (doctor.getDepartmentID() != null) {
            Long deptId = doctor.getDepartmentID();
            Department department = departmentRepository.findById(deptId)
                    .filter(dep -> dep.getDelStatus() == 0)
                    .orElseThrow(() ->
                            new IllegalArgumentException("Department not found with ID: " + deptId));
        }

        LocalDateTime now = LocalDateTime.now();
        doctor.setDelStatus(0);
        doctor.setCreateTime(now);
        doctor.setUpdateTime(now);

        return doctorRepository.save(doctor);
    }



    @Override
    public Page<Doctor> getDoctors(
            int page,
            int size,
            Long departmentID,
            String name,
            String gender,
            String specialization
    ) {
        if (page < 0) {
            page = 0;
        }
        if (size <= 0) {
            size = 10;
        }

        List<Doctor> all = doctorRepository.findByDelStatus(0);
        String nameFilter = name != null ? name.trim().toLowerCase(Locale.ROOT) : null;
        String genderFilter = gender != null ? gender.trim() : null;
        String specializationFilter = specialization != null ? specialization.trim().toLowerCase(Locale.ROOT) : null;

        List<Doctor> filtered = all.stream()
                .filter(d -> {
                    if (departmentID != null) {
                        if (d.getDepartmentID() == null || !departmentID.equals(d.getDepartmentID())) {
                            return false;
                        }
                    }
                    if (nameFilter != null && !nameFilter.isEmpty()) {
                        if (d.getName() == null ||
                                !d.getName().toLowerCase(Locale.ROOT).contains(nameFilter)) {
                            return false;
                        }
                    }
                    if (genderFilter != null && !genderFilter.isEmpty()) {
                        if (d.getGender() == null ||
                                !d.getGender().equalsIgnoreCase(genderFilter)) {
                            return false;
                        }
                    }
                    if (specializationFilter != null && !specializationFilter.isEmpty()) {
                        if (d.getSpecialization() == null ||
                                !d.getSpecialization().toLowerCase(Locale.ROOT)
                                        .contains(specializationFilter)) {
                            return false;
                        }
                    }
                    return true;
                })
                .collect(Collectors.toList());

        int total = filtered.size();
        int fromIndex = page * size;
        if (fromIndex >= total) {
            PageRequest pageRequest = PageRequest.of(page, size);
            return new PageImpl<>(List.of(), pageRequest, total);
        }
        int toIndex = Math.min(fromIndex + size, total);
        List<Doctor> pageContent = filtered.subList(fromIndex, toIndex);

        PageRequest pageRequest = PageRequest.of(page, size);
        return new PageImpl<>(pageContent, pageRequest, total);
    }

    @Override
    public Doctor getDoctorById(Long id) {
        return doctorRepository.findById(id)
                .filter(d -> d.getDelStatus() != null && d.getDelStatus() == 0)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found with ID: " + id));
    }

    @Override
    public Doctor updateDoctor(Long id, Doctor newData) {
        Doctor existing = doctorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found with ID: " + id));

        if (existing.getDelStatus() != null && existing.getDelStatus() == 1) {
            throw new IllegalArgumentException("Doctor not found with ID: " + id);
        }

        if (newData.getName() != null) {
            existing.setName(newData.getName());
        }
        if (newData.getGender() != null) {
            existing.setGender(newData.getGender());
        }
        if (newData.getPhoneNumber() != null) {
            existing.setPhoneNumber(newData.getPhoneNumber());
        }
        if (newData.getSpecialization() != null) {
            existing.setSpecialization(newData.getSpecialization());
        }
        if (newData.getDepartmentID() != null) {
            Long deptId = newData.getDepartmentID();
            Department department = departmentRepository.findById(deptId)
                    .filter(dep -> dep.getDelStatus() == 0)
                    .orElseThrow(() ->
                            new IllegalArgumentException("Department not found with ID: " + deptId));
            existing.setDepartmentID(deptId);
        }

        existing.setUpdateTime(LocalDateTime.now());
        return doctorRepository.save(existing);
    }

    @Override
    public void deleteDoctor(Long id) {
        Doctor existing = doctorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found with ID: " + id));

        if (existing.getDelStatus() != null && existing.getDelStatus() == 1) {
            throw new IllegalArgumentException("Doctor not found with ID: " + id);
        }

        existing.setDelStatus(1);
        existing.setUpdateTime(LocalDateTime.now());
        doctorRepository.save(existing);
    }
}
