package com.hospital.hms.service;

import com.hospital.hms.dto.Dtos.*;
import com.hospital.hms.entity.Patient;
import com.hospital.hms.exception.ResourceNotFoundException;
import com.hospital.hms.repository.PatientRepository;
import com.hospital.hms.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PatientService {
    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public PatientService(PatientRepository patientRepository, UserRepository userRepository,
                          PasswordEncoder passwordEncoder) {
        this.patientRepository = patientRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<PatientResponse> findAll() {
        return patientRepository.findAll().stream().map(DtoMapper::patient).toList();
    }

    public PatientResponse findById(Long id) {
        return DtoMapper.patient(getPatient(id));
    }

    @Transactional
    public PatientResponse updateSelf(Patient patient, PatientUpdateRequest request) {
        applyUpdate(patient, request);
        return DtoMapper.patient(patientRepository.save(patient));
    }

    @Transactional
    public PatientResponse create(PatientCreateRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }
        Patient patient = new Patient(request.fullName().trim(), request.email().trim().toLowerCase(),
                passwordEncoder.encode(request.password()), request.phone(), request.dateOfBirth(),
                request.address(), request.bloodGroup());
        return DtoMapper.patient(patientRepository.save(patient));
    }

    @Transactional
    public PatientResponse update(Long id, PatientUpdateRequest request) {
        Patient patient = getPatient(id);
        applyUpdate(patient, request);
        return DtoMapper.patient(patientRepository.save(patient));
    }

    @Transactional
    public void deactivate(Long id) {
        Patient patient = getPatient(id);
        patient.setActive(false);
        patientRepository.save(patient);
    }

    private void applyUpdate(Patient patient, PatientUpdateRequest request) {
        patient.setFullName(request.fullName().trim());
        patient.setPhone(request.phone());
        patient.setDateOfBirth(request.dateOfBirth());
        patient.setAddress(request.address());
        patient.setBloodGroup(request.bloodGroup());
    }

    private Patient getPatient(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id " + id));
    }
}
