package com.hospital.hms.service;

import com.hospital.hms.domain.Role;
import com.hospital.hms.dto.Dtos.*;
import com.hospital.hms.entity.*;
import com.hospital.hms.exception.ResourceNotFoundException;
import com.hospital.hms.repository.DoctorRepository;
import com.hospital.hms.repository.MedicalRecordRepository;
import com.hospital.hms.repository.PatientRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MedicalRecordService {
    private final MedicalRecordRepository recordRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentService appointmentService;

    public MedicalRecordService(MedicalRecordRepository recordRepository, PatientRepository patientRepository,
                                DoctorRepository doctorRepository, AppointmentService appointmentService) {
        this.recordRepository = recordRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.appointmentService = appointmentService;
    }

    @Transactional(readOnly = true)
    public List<MedicalRecordResponse> findMine(User user) {
        List<MedicalRecord> records;
        if (user.getRole() == Role.PATIENT) {
            records = recordRepository.findByPatient_IdAndActiveTrueOrderByRecordDateDesc(user.getId());
        } else if (user.getRole() == Role.DOCTOR) {
            records = recordRepository.findByDoctor_IdAndActiveTrueOrderByRecordDateDesc(user.getId());
        } else {
            records = recordRepository.findByActiveTrueOrderByRecordDateDesc();
        }
        return records.stream().map(DtoMapper::medicalRecord).toList();
    }

    @Transactional(readOnly = true)
    public List<MedicalRecordResponse> findForPatient(Long patientId, User actor) {
        ensureCanViewPatient(patientId, actor);
        return recordRepository.findByPatient_IdAndActiveTrueOrderByRecordDateDesc(patientId)
                .stream().map(DtoMapper::medicalRecord).toList();
    }

    @Transactional
    public MedicalRecordResponse create(User actor, MedicalRecordRequest request) {
        if (actor.getRole() != Role.DOCTOR && actor.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Only a doctor or administrator can create a medical record.");
        }
        Patient patient = patientRepository.findById(request.patientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found."));
        Doctor doctor;
        if (actor instanceof Doctor loggedInDoctor) {
            if (!appointmentService.doctorHasPatientRelationship(loggedInDoctor.getId(), patient.getId())) {
                throw new AccessDeniedException("You can only create records for patients assigned to you.");
            }
            if (request.doctorId() != null && !request.doctorId().equals(loggedInDoctor.getId())) {
                throw new AccessDeniedException("You cannot create a record under another doctor's name.");
            }
            doctor = loggedInDoctor;
        } else {
            if (request.doctorId() == null) {
                throw new IllegalArgumentException("doctorId is required when an administrator creates a record.");
            }
            doctor = doctorRepository.findById(request.doctorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Doctor not found."));
            if (!doctor.isActive()) throw new IllegalArgumentException("Select an active doctor.");
        }
        MedicalRecord record = new MedicalRecord(patient, doctor, request.title(), request.recordType(), request.description());
        return DtoMapper.medicalRecord(recordRepository.save(record));
    }

    @Transactional
    public MedicalRecordResponse update(Long id, User actor, MedicalRecordUpdateRequest request) {
        MedicalRecord record = getRecord(id);
        ensureCanManage(record, actor);
        record.setTitle(request.title());
        record.setRecordType(request.recordType());
        record.setDescription(request.description());
        return DtoMapper.medicalRecord(recordRepository.save(record));
    }

    @Transactional
    public void deactivate(Long id, User actor) {
        MedicalRecord record = getRecord(id);
        ensureCanManage(record, actor);
        record.setActive(false);
        recordRepository.save(record);
    }

    private void ensureCanViewPatient(Long patientId, User actor) {
        if (actor.getRole() == Role.ADMIN) return;
        if (actor.getRole() == Role.PATIENT && actor.getId().equals(patientId)) return;
        if (actor.getRole() == Role.DOCTOR
                && appointmentService.doctorHasPatientRelationship(actor.getId(), patientId)) return;
        throw new AccessDeniedException("You are not authorized to view this patient's records.");
    }

    private void ensureCanManage(MedicalRecord record, User actor) {
        if (actor.getRole() == Role.ADMIN) return;
        if (actor.getRole() == Role.DOCTOR && record.getDoctor().getId().equals(actor.getId())) return;
        throw new AccessDeniedException("You cannot modify this medical record.");
    }

    private MedicalRecord getRecord(Long id) {
        return recordRepository.findById(id).filter(MedicalRecord::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Medical record not found with id " + id));
    }
}
