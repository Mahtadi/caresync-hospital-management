package com.hospital.hms.service;

import com.hospital.hms.domain.AppointmentStatus;
import com.hospital.hms.domain.Role;
import com.hospital.hms.dto.Dtos.*;
import com.hospital.hms.entity.Appointment;
import com.hospital.hms.entity.User;
import com.hospital.hms.repository.AppointmentRepository;
import com.hospital.hms.repository.DepartmentRepository;
import com.hospital.hms.repository.DoctorRepository;
import com.hospital.hms.repository.MedicalRecordRepository;
import com.hospital.hms.repository.PatientRepository;
import com.hospital.hms.repository.PrescriptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class DashboardService {
    private final PatientRepository patients;
    private final DoctorRepository doctors;
    private final AppointmentRepository appointments;
    private final DepartmentRepository departments;
    private final PrescriptionRepository prescriptions;
    private final MedicalRecordRepository medicalRecords;

    public DashboardService(PatientRepository patients, DoctorRepository doctors,
                            AppointmentRepository appointments, DepartmentRepository departments,
                            PrescriptionRepository prescriptions, MedicalRecordRepository medicalRecords) {
        this.patients = patients;
        this.doctors = doctors;
        this.appointments = appointments;
        this.departments = departments;
        this.prescriptions = prescriptions;
        this.medicalRecords = medicalRecords;
    }

    public DashboardStats adminStats() {
        return new DashboardStats(patients.countByActiveTrue(), doctors.countByActiveTrue(),
                appointments.count(), departments.countByActiveTrue(),
                appointments.countByStatus(AppointmentStatus.PENDING),
                appointments.countByStatus(AppointmentStatus.COMPLETED));
    }

    @Transactional(readOnly = true)
    public PatientDashboardStats patientStats(Long patientId) {
        List<Appointment> patientAppointments = appointments.findByPatient_IdOrderByAppointmentTimeDesc(patientId);
        LocalDateTime now = LocalDateTime.now();
        long upcoming = patientAppointments.stream()
                .filter(a -> a.getAppointmentTime().isAfter(now))
                .filter(a -> a.getStatus() == AppointmentStatus.PENDING || a.getStatus() == AppointmentStatus.CONFIRMED)
                .count();
        long prescriptionCount = prescriptions.findByPatient_IdAndActiveTrueOrderByIssuedAtDesc(patientId).size();
        long recordCount = medicalRecords.findByPatient_IdAndActiveTrueOrderByRecordDateDesc(patientId).size();
        return new PatientDashboardStats(patientAppointments.size(), upcoming, prescriptionCount, recordCount);
    }

    @Transactional(readOnly = true)
    public DoctorDashboardStats doctorStats(Long doctorId) {
        List<Appointment> doctorAppointments = appointments.findByDoctor_IdOrderByAppointmentTimeDesc(doctorId);
        LocalDate today = LocalDate.now();
        long todayCount = doctorAppointments.stream()
                .filter(a -> a.getAppointmentTime().toLocalDate().equals(today))
                .filter(a -> a.getStatus() != AppointmentStatus.CANCELLED && a.getStatus() != AppointmentStatus.REJECTED)
                .count();
        long assignedPatients = doctorAppointments.stream()
                .map(a -> a.getPatient().getId()).distinct().count();
        long pending = doctorAppointments.stream()
                .filter(a -> a.getStatus() == AppointmentStatus.PENDING).count();
        List<AppointmentResponse> recent = doctorAppointments.stream().limit(5)
                .map(DtoMapper::appointment).toList();
        return new DoctorDashboardStats(todayCount, assignedPatients, pending, recent);
    }
}
