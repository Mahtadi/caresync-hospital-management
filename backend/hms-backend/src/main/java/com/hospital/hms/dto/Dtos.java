package com.hospital.hms.dto;

import com.hospital.hms.domain.AppointmentStatus;
import com.hospital.hms.domain.Role;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class Dtos {
    private Dtos() {}

    public record RegisterRequest(
            @NotBlank @Size(max = 120) String fullName,
            @NotBlank @Email @Size(max = 180) String email,
            @NotBlank @Size(min = 8, max = 100) String password,
            @Size(max = 30) String phone,
            @Past LocalDate dateOfBirth,
            @Size(max = 300) String address,
            @Size(max = 8) String bloodGroup) {}

    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}
    public record UserSummary(Long id, String fullName, String email, String phone, Role role) {}
    public record AuthResponse(String token, String tokenType, UserSummary user) {}

    public record PatientUpdateRequest(
            @NotBlank @Size(max = 120) String fullName,
            @Size(max = 30) String phone,
            @Past LocalDate dateOfBirth,
            @Size(max = 300) String address,
            @Size(max = 8) String bloodGroup) {}
    public record PatientCreateRequest(
            @NotBlank @Size(max = 120) String fullName,
            @NotBlank @Email @Size(max = 180) String email,
            @NotBlank @Size(min = 8, max = 100) String password,
            @Size(max = 30) String phone,
            @Past LocalDate dateOfBirth,
            @Size(max = 300) String address,
            @Size(max = 8) String bloodGroup) {}
    public record PatientResponse(Long id, String fullName, String email, String phone,
                                  LocalDate dateOfBirth, String address, String bloodGroup,
                                  boolean active, LocalDateTime createdAt) {}

    public record DoctorCreateRequest(
            @NotBlank @Size(max = 120) String fullName,
            @NotBlank @Email @Size(max = 180) String email,
            @NotBlank @Size(min = 8, max = 100) String password,
            @Size(max = 30) String phone,
            @NotBlank @Size(max = 120) String specialization,
            @Size(max = 160) String qualification,
            @DecimalMin("0.00") BigDecimal consultationFee,
            Long departmentId) {}
    public record DoctorUpdateRequest(
            @NotBlank @Size(max = 120) String fullName,
            @Size(max = 30) String phone,
            @NotBlank @Size(max = 120) String specialization,
            @Size(max = 160) String qualification,
            @DecimalMin("0.00") BigDecimal consultationFee,
            Long departmentId) {}
    public record DoctorResponse(Long id, String fullName, String email, String phone,
                                  String specialization, String qualification,
                                  BigDecimal consultationFee, Long departmentId,
                                  String departmentName, boolean active) {}

    public record DepartmentRequest(@NotBlank @Size(max = 100) String name,
                                    @Size(max = 500) String description) {}
    public record DepartmentResponse(Long id, String name, String description, boolean active) {}

    public record AppointmentRequest(@NotNull Long doctorId,
                                     @NotNull @Future LocalDateTime appointmentTime,
                                     @NotBlank @Size(max = 1000) String reason) {}
    public record AppointmentStatusRequest(@NotNull AppointmentStatus status) {}
    public record AppointmentResponse(Long id, Long patientId, String patientName,
                                      Long doctorId, String doctorName, String specialization,
                                      LocalDateTime appointmentTime, String reason,
                                      AppointmentStatus status, LocalDateTime createdAt) {}

    public record PrescriptionRequest(@NotNull Long appointmentId,
                                      @NotBlank @Size(max = 180) String medication,
                                      @NotBlank @Size(max = 180) String dosage,
                                      @Size(max = 1000) String instructions) {}
    public record PrescriptionUpdateRequest(@NotBlank @Size(max = 180) String medication,
                                            @NotBlank @Size(max = 180) String dosage,
                                            @Size(max = 1000) String instructions) {}
    public record PrescriptionResponse(Long id, Long appointmentId, Long patientId,
                                       String patientName, Long doctorId, String doctorName,
                                       String medication, String dosage, String instructions,
                                       LocalDateTime issuedAt) {}

    public record MedicalRecordRequest(@NotNull Long patientId,
                                       Long doctorId,
                                       @NotBlank @Size(max = 180) String title,
                                       @NotBlank @Size(max = 80) String recordType,
                                       @NotBlank @Size(max = 4000) String description) {}
    public record MedicalRecordUpdateRequest(@NotBlank @Size(max = 180) String title,
                                             @NotBlank @Size(max = 80) String recordType,
                                             @NotBlank @Size(max = 4000) String description) {}
    public record MedicalRecordResponse(Long id, Long patientId, String patientName,
                                         Long doctorId, String doctorName, String title,
                                         String recordType, String description,
                                         LocalDateTime recordDate) {}

    public record DashboardStats(long totalPatients, long totalDoctors, long totalAppointments,
                                 long totalDepartments, long pendingAppointments,
                                 long completedAppointments) {}
    public record PatientDashboardStats(long totalAppointments, long upcomingAppointments,
                                        long prescriptionCount, long medicalRecordCount) {}
    public record DoctorDashboardStats(long todayAppointments, long totalAssignedPatients,
                                       long pendingAppointmentRequests,
                                       java.util.List<AppointmentResponse> recentAppointments) {}
}
