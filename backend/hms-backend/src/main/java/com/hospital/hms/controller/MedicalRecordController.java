package com.hospital.hms.controller;

import com.hospital.hms.dto.Dtos.*;
import com.hospital.hms.entity.User;
import com.hospital.hms.service.MedicalRecordService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medical-records")
public class MedicalRecordController {
    private final MedicalRecordService medicalRecordService;

    public MedicalRecordController(MedicalRecordService medicalRecordService) {
        this.medicalRecordService = medicalRecordService;
    }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('PATIENT','DOCTOR','ADMIN')")
    public List<MedicalRecordResponse> mine(@AuthenticationPrincipal User user) {
        return medicalRecordService.findMine(user);
    }

    @GetMapping("/patient/{patientId}")
    public List<MedicalRecordResponse> forPatient(@PathVariable Long patientId,
                                                   @AuthenticationPrincipal User user) {
        return medicalRecordService.findForPatient(patientId, user);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    public MedicalRecordResponse create(@AuthenticationPrincipal User user,
                                        @Valid @RequestBody MedicalRecordRequest request) {
        return medicalRecordService.create(user, request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    public MedicalRecordResponse update(@PathVariable Long id, @AuthenticationPrincipal User user,
                                        @Valid @RequestBody MedicalRecordUpdateRequest request) {
        return medicalRecordService.update(id, user, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    public void deactivate(@PathVariable Long id, @AuthenticationPrincipal User user) {
        medicalRecordService.deactivate(id, user);
    }
}
