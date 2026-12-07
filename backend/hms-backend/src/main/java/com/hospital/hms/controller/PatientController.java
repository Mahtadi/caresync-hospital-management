package com.hospital.hms.controller;

import com.hospital.hms.dto.Dtos.*;
import com.hospital.hms.entity.Patient;
import com.hospital.hms.service.PatientService;
import com.hospital.hms.service.DashboardService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
public class PatientController {
    private final PatientService patientService;
    private final DashboardService dashboardService;

    public PatientController(PatientService patientService, DashboardService dashboardService) {
        this.patientService = patientService;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('PATIENT')")
    public PatientDashboardStats dashboard(@AuthenticationPrincipal Patient patient) {
        return dashboardService.patientStats(patient.getId());
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    public PatientResponse me(@AuthenticationPrincipal Patient patient) {
        return patientService.findById(patient.getId());
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    public PatientResponse updateMe(@AuthenticationPrincipal Patient patient,
                                    @Valid @RequestBody PatientUpdateRequest request) {
        return patientService.updateSelf(patient, request);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<PatientResponse> findAll() { return patientService.findAll(); }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public PatientResponse findById(@PathVariable Long id) { return patientService.findById(id); }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public PatientResponse create(@Valid @RequestBody PatientCreateRequest request) {
        return patientService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public PatientResponse update(@PathVariable Long id, @Valid @RequestBody PatientUpdateRequest request) {
        return patientService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void deactivate(@PathVariable Long id) { patientService.deactivate(id); }
}
