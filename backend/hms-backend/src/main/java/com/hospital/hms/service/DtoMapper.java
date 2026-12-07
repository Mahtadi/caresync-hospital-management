package com.hospital.hms.service;

import com.hospital.hms.dto.Dtos.*;
import com.hospital.hms.entity.*;

public final class DtoMapper {
    private DtoMapper() {}

    public static UserSummary user(User user) {
        return new UserSummary(user.getId(), user.getFullName(), user.getEmail(), user.getPhone(), user.getRole());
    }

    public static PatientResponse patient(Patient patient) {
        return new PatientResponse(patient.getId(), patient.getFullName(), patient.getEmail(), patient.getPhone(),
                patient.getDateOfBirth(), patient.getAddress(), patient.getBloodGroup(),
                patient.isActive(), patient.getCreatedAt());
    }

    public static DoctorResponse doctor(Doctor doctor) {
        return new DoctorResponse(doctor.getId(), doctor.getFullName(), doctor.getEmail(), doctor.getPhone(),
                doctor.getSpecialization(), doctor.getQualification(), doctor.getConsultationFee(),
                doctor.getDepartment() == null ? null : doctor.getDepartment().getId(),
                doctor.getDepartment() == null ? null : doctor.getDepartment().getName(), doctor.isActive());
    }

    public static DepartmentResponse department(Department department) {
        return new DepartmentResponse(department.getId(), department.getName(),
                department.getDescription(), department.isActive());
    }

    public static AppointmentResponse appointment(Appointment appointment) {
        return new AppointmentResponse(appointment.getId(), appointment.getPatient().getId(),
                appointment.getPatient().getFullName(), appointment.getDoctor().getId(),
                appointment.getDoctor().getFullName(), appointment.getDoctor().getSpecialization(),
                appointment.getAppointmentTime(), appointment.getReason(), appointment.getStatus(),
                appointment.getCreatedAt());
    }

    public static PrescriptionResponse prescription(Prescription prescription) {
        return new PrescriptionResponse(prescription.getId(), prescription.getAppointment().getId(),
                prescription.getPatient().getId(), prescription.getPatient().getFullName(),
                prescription.getDoctor().getId(), prescription.getDoctor().getFullName(),
                prescription.getMedication(), prescription.getDosage(), prescription.getInstructions(),
                prescription.getIssuedAt());
    }

    public static MedicalRecordResponse medicalRecord(MedicalRecord record) {
        return new MedicalRecordResponse(record.getId(), record.getPatient().getId(),
                record.getPatient().getFullName(), record.getDoctor().getId(),
                record.getDoctor().getFullName(), record.getTitle(), record.getRecordType(),
                record.getDescription(), record.getRecordDate());
    }
}
