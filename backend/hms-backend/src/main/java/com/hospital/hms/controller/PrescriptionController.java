package com.hospital.hms.controller;

import com.hospital.hms.dto.Dtos.*;
import com.hospital.hms.entity.Doctor;
import com.hospital.hms.entity.User;
import com.hospital.hms.service.PrescriptionService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {
    private final PrescriptionService prescriptionService;

    public PrescriptionController(PrescriptionService prescriptionService) { this.prescriptionService = prescriptionService; }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('PATIENT','DOCTOR','ADMIN')")
    public List<PrescriptionResponse> mine(@AuthenticationPrincipal User user) {
        return prescriptionService.findMine(user);
    }

    @PostMapping
    @PreAuthorize("hasRole('DOCTOR')")
    public PrescriptionResponse create(@AuthenticationPrincipal Doctor doctor,
                                       @Valid @RequestBody PrescriptionRequest request) {
        return prescriptionService.create(doctor, request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    public PrescriptionResponse update(@PathVariable Long id, @AuthenticationPrincipal User user,
                                       @Valid @RequestBody PrescriptionUpdateRequest request) {
        return prescriptionService.update(id, user, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    public void deactivate(@PathVariable Long id, @AuthenticationPrincipal User user) {
        prescriptionService.deactivate(id, user);
    }
}
