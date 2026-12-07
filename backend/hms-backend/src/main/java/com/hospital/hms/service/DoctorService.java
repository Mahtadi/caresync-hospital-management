package com.hospital.hms.service;

import com.hospital.hms.dto.Dtos.*;
import com.hospital.hms.entity.Department;
import com.hospital.hms.entity.Doctor;
import com.hospital.hms.exception.ResourceNotFoundException;
import com.hospital.hms.repository.DepartmentRepository;
import com.hospital.hms.repository.DoctorRepository;
import com.hospital.hms.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class DoctorService {
    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DoctorService(DoctorRepository doctorRepository, DepartmentRepository departmentRepository,
                         UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.doctorRepository = doctorRepository;
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<DoctorResponse> findAll(String search, Long departmentId) {
        String term = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        return doctorRepository.findAll().stream()
                .filter(Doctor::isActive)
                .filter(d -> departmentId == null || (d.getDepartment() != null && d.getDepartment().getId().equals(departmentId)))
                .filter(d -> term.isBlank() || d.getFullName().toLowerCase(Locale.ROOT).contains(term)
                        || d.getSpecialization().toLowerCase(Locale.ROOT).contains(term))
                .map(DtoMapper::doctor).toList();
    }

    @Transactional(readOnly = true)
    public DoctorResponse findById(Long id) {
        Doctor doctor = getDoctor(id);
        if (!doctor.isActive()) throw new ResourceNotFoundException("Doctor is not available.");
        return DtoMapper.doctor(doctor);
    }

    @Transactional
    public DoctorResponse create(DoctorCreateRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }
        Department department = findDepartment(request.departmentId());
        Doctor doctor = new Doctor(request.fullName().trim(), request.email().trim().toLowerCase(),
                passwordEncoder.encode(request.password()), request.phone(), request.specialization(),
                request.qualification(), request.consultationFee(), department);
        return DtoMapper.doctor(doctorRepository.save(doctor));
    }

    @Transactional
    public DoctorResponse updateSelf(Doctor doctor, DoctorUpdateRequest request) {
        applyUpdate(doctor, request);
        return DtoMapper.doctor(doctorRepository.save(doctor));
    }

    @Transactional
    public DoctorResponse update(Long id, DoctorUpdateRequest request) {
        Doctor doctor = getDoctor(id);
        applyUpdate(doctor, request);
        return DtoMapper.doctor(doctorRepository.save(doctor));
    }

    @Transactional
    public void deactivate(Long id) {
        Doctor doctor = getDoctor(id);
        doctor.setActive(false);
        doctorRepository.save(doctor);
    }

    private void applyUpdate(Doctor doctor, DoctorUpdateRequest request) {
        doctor.setFullName(request.fullName().trim());
        doctor.setPhone(request.phone());
        doctor.setSpecialization(request.specialization());
        doctor.setQualification(request.qualification());
        doctor.setConsultationFee(request.consultationFee());
        doctor.setDepartment(findDepartment(request.departmentId()));
    }

    private Department findDepartment(Long departmentId) {
        if (departmentId == null) return null;
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id " + departmentId));
        if (!department.isActive()) throw new IllegalArgumentException("Cannot assign a doctor to an inactive department.");
        return department;
    }

    private Doctor getDoctor(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id " + id));
    }
}
