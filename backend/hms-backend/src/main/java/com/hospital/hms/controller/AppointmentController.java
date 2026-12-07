package com.hospital.hms.controller;

import com.hospital.hms.domain.AppointmentStatus;
import com.hospital.hms.dto.Dtos.*;
import com.hospital.hms.entity.Patient;
import com.hospital.hms.entity.User;
import com.hospital.hms.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {
    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) { this.appointmentService = appointmentService; }

    @PostMapping
    @PreAuthorize("hasRole('PATIENT')")
    public AppointmentResponse book(@AuthenticationPrincipal Patient patient,
                                    @Valid @RequestBody AppointmentRequest request) {
        return appointmentService.book(patient, request);
    }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('PATIENT','DOCTOR','ADMIN')")
    public List<AppointmentResponse> mine(@AuthenticationPrincipal User user) {
        return appointmentService.findMine(user);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<AppointmentResponse> all() { return appointmentService.findAll(); }

    @GetMapping("/{id}")
    public AppointmentResponse findById(@PathVariable Long id, @AuthenticationPrincipal User user) {
        return appointmentService.findById(id, user);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    public AppointmentResponse updateStatus(@PathVariable Long id, @AuthenticationPrincipal User user,
                                             @Valid @RequestBody AppointmentStatusRequest request) {
        return appointmentService.updateStatus(id, user, request.status());
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('PATIENT','ADMIN')")
    public AppointmentResponse cancel(@PathVariable Long id, @AuthenticationPrincipal User user) {
        if (user instanceof Patient patient) return appointmentService.cancelByPatient(id, patient);
        return appointmentService.updateStatus(id, user, AppointmentStatus.CANCELLED);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public AppointmentResponse remove(@PathVariable Long id, @AuthenticationPrincipal User user) {
        // Appointment history is retained; DELETE is implemented as a cancellation.
        return appointmentService.updateStatus(id, user, AppointmentStatus.CANCELLED);
    }
}
