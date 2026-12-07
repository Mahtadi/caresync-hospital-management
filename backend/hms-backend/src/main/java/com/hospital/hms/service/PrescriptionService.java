package com.hospital.hms.service;

import com.hospital.hms.domain.AppointmentStatus;
import com.hospital.hms.domain.Role;
import com.hospital.hms.dto.Dtos.*;
import com.hospital.hms.entity.*;
import com.hospital.hms.exception.ResourceNotFoundException;
import com.hospital.hms.repository.AppointmentRepository;
import com.hospital.hms.repository.PrescriptionRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PrescriptionService {
    private final PrescriptionRepository prescriptionRepository;
    private final AppointmentRepository appointmentRepository;

    public PrescriptionService(PrescriptionRepository prescriptionRepository, AppointmentRepository appointmentRepository) {
        this.prescriptionRepository = prescriptionRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Transactional(readOnly = true)
    public List<PrescriptionResponse> findMine(User user) {
        List<Prescription> prescriptions;
        if (user.getRole() == Role.PATIENT) {
            prescriptions = prescriptionRepository.findByPatient_IdAndActiveTrueOrderByIssuedAtDesc(user.getId());
        } else if (user.getRole() == Role.DOCTOR) {
            prescriptions = prescriptionRepository.findByDoctor_IdAndActiveTrueOrderByIssuedAtDesc(user.getId());
        } else {
            prescriptions = prescriptionRepository.findByActiveTrueOrderByIssuedAtDesc();
        }
        return prescriptions.stream().map(DtoMapper::prescription).toList();
    }

    @Transactional
    public PrescriptionResponse create(Doctor doctor, PrescriptionRequest request) {
        Appointment appointment = appointmentRepository.findById(request.appointmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found."));
        if (!appointment.getDoctor().getId().equals(doctor.getId())) {
            throw new AccessDeniedException("You can only prescribe for your own appointments.");
        }
        if (appointment.getStatus() != AppointmentStatus.CONFIRMED
                && appointment.getStatus() != AppointmentStatus.COMPLETED) {
            throw new IllegalArgumentException("A prescription requires a confirmed or completed appointment.");
        }
        Prescription prescription = new Prescription(appointment, request.medication(), request.dosage(), request.instructions());
        return DtoMapper.prescription(prescriptionRepository.save(prescription));
    }

    @Transactional
    public PrescriptionResponse update(Long id, User actor, PrescriptionUpdateRequest request) {
        Prescription prescription = getPrescription(id);
        ensureCanManage(prescription, actor);
        prescription.setMedication(request.medication());
        prescription.setDosage(request.dosage());
        prescription.setInstructions(request.instructions());
        return DtoMapper.prescription(prescriptionRepository.save(prescription));
    }

    @Transactional
    public void deactivate(Long id, User actor) {
        Prescription prescription = getPrescription(id);
        ensureCanManage(prescription, actor);
        prescription.setActive(false);
        prescriptionRepository.save(prescription);
    }

    private void ensureCanManage(Prescription prescription, User actor) {
        if (actor.getRole() == Role.ADMIN) return;
        if (actor.getRole() == Role.DOCTOR && prescription.getDoctor().getId().equals(actor.getId())) return;
        throw new AccessDeniedException("You cannot modify this prescription.");
    }

    private Prescription getPrescription(Long id) {
        return prescriptionRepository.findById(id)
                .filter(Prescription::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription not found with id " + id));
    }
}
