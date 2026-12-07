package com.hospital.hms.service;

import com.hospital.hms.domain.AppointmentStatus;
import com.hospital.hms.domain.Role;
import com.hospital.hms.dto.Dtos.*;
import com.hospital.hms.entity.*;
import com.hospital.hms.exception.ResourceNotFoundException;
import com.hospital.hms.repository.AppointmentRepository;
import com.hospital.hms.repository.DoctorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppointmentService {
    private static final List<AppointmentStatus> SLOT_RESERVING =
            List.of(AppointmentStatus.PENDING, AppointmentStatus.CONFIRMED);

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;

    public AppointmentService(AppointmentRepository appointmentRepository, DoctorRepository doctorRepository) {
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
    }

    @Transactional
    public AppointmentResponse book(Patient patient, AppointmentRequest request) {
        Doctor doctor = doctorRepository.findById(request.doctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found."));
        if (!doctor.isActive()) throw new IllegalArgumentException("This doctor is not accepting appointments.");
        LocalDateTime time = request.appointmentTime();
        LocalDateTime start = time.minusMinutes(29);
        LocalDateTime end = time.plusMinutes(29);
        if (appointmentRepository.existsByDoctor_IdAndAppointmentTimeBetweenAndStatusIn(
                doctor.getId(), start, end, SLOT_RESERVING)) {
            throw new IllegalArgumentException("The doctor already has an appointment close to this time.");
        }
        if (appointmentRepository.existsByPatient_IdAndAppointmentTimeBetweenAndStatusIn(
                patient.getId(), start, end, SLOT_RESERVING)) {
            throw new IllegalArgumentException("You already have an appointment close to this time.");
        }
        Appointment appointment = new Appointment(patient, doctor, time, request.reason().trim());
        return DtoMapper.appointment(appointmentRepository.save(appointment));
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> findMine(User user) {
        if (user.getRole() == Role.PATIENT) {
            return appointmentRepository.findByPatient_IdOrderByAppointmentTimeDesc(user.getId())
                    .stream().map(DtoMapper::appointment).toList();
        }
        if (user.getRole() == Role.DOCTOR) {
            return appointmentRepository.findByDoctor_IdOrderByAppointmentTimeDesc(user.getId())
                    .stream().map(DtoMapper::appointment).toList();
        }
        return appointmentRepository.findAll().stream().map(DtoMapper::appointment).toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> findAll() {
        return appointmentRepository.findAll().stream().map(DtoMapper::appointment).toList();
    }

    @Transactional(readOnly = true)
    public AppointmentResponse findById(Long id, User actor) {
        Appointment appointment = getAppointment(id);
        ensureCanView(appointment, actor);
        return DtoMapper.appointment(appointment);
    }

    @Transactional
    public AppointmentResponse updateStatus(Long id, User actor, AppointmentStatus nextStatus) {
        Appointment appointment = getAppointment(id);
        if (actor.getRole() == Role.DOCTOR && !appointment.getDoctor().getId().equals(actor.getId())) {
            throw new org.springframework.security.access.AccessDeniedException("This appointment is assigned to another doctor.");
        }
        if (actor.getRole() == Role.PATIENT) {
            throw new org.springframework.security.access.AccessDeniedException("Patients cannot change appointment status here.");
        }
        boolean allowed = switch (appointment.getStatus()) {
            case PENDING -> nextStatus == AppointmentStatus.CONFIRMED
                    || nextStatus == AppointmentStatus.REJECTED || nextStatus == AppointmentStatus.CANCELLED;
            case CONFIRMED -> nextStatus == AppointmentStatus.COMPLETED || nextStatus == AppointmentStatus.CANCELLED;
            default -> false;
        };
        if (!allowed) throw new IllegalArgumentException("That appointment status transition is not allowed.");
        appointment.setStatus(nextStatus);
        return DtoMapper.appointment(appointmentRepository.save(appointment));
    }

    @Transactional
    public AppointmentResponse cancelByPatient(Long id, Patient patient) {
        Appointment appointment = getAppointment(id);
        if (!appointment.getPatient().getId().equals(patient.getId())) {
            throw new org.springframework.security.access.AccessDeniedException("You can only cancel your own appointments.");
        }
        if (appointment.getStatus() != AppointmentStatus.PENDING && appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new IllegalArgumentException("This appointment can no longer be cancelled.");
        }
        appointment.setStatus(AppointmentStatus.CANCELLED);
        return DtoMapper.appointment(appointmentRepository.save(appointment));
    }

    @Transactional(readOnly = true)
    public boolean doctorHasPatientRelationship(Long doctorId, Long patientId) {
        return appointmentRepository.existsByDoctor_IdAndPatient_IdAndStatusIn(doctorId, patientId,
                List.of(AppointmentStatus.CONFIRMED, AppointmentStatus.COMPLETED));
    }

    private void ensureCanView(Appointment appointment, User actor) {
        if (actor.getRole() == Role.ADMIN) return;
        if (actor.getRole() == Role.PATIENT && appointment.getPatient().getId().equals(actor.getId())) return;
        if (actor.getRole() == Role.DOCTOR && appointment.getDoctor().getId().equals(actor.getId())) return;
        throw new org.springframework.security.access.AccessDeniedException("You cannot view this appointment.");
    }

    private Appointment getAppointment(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id " + id));
    }
}
