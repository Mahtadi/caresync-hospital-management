package com.hospital.hms.controller;

import com.hospital.hms.dto.Dtos.*;
import com.hospital.hms.entity.Doctor;
import com.hospital.hms.service.DoctorService;
import com.hospital.hms.service.DashboardService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {
    private final DoctorService doctorService;
    private final DashboardService dashboardService;

    public DoctorController(DoctorService doctorService, DashboardService dashboardService) {
        this.doctorService = doctorService;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('DOCTOR')")
    public DoctorDashboardStats dashboard(@AuthenticationPrincipal Doctor doctor) {
        return dashboardService.doctorStats(doctor.getId());
    }

    @GetMapping
    public List<DoctorResponse> findAll(@RequestParam(required = false) String search,
                                        @RequestParam(required = false) Long departmentId) {
        return doctorService.findAll(search, departmentId);
    }

    @GetMapping("/{id}")
    public DoctorResponse findById(@PathVariable Long id) { return doctorService.findById(id); }

    @GetMapping("/me")
    @PreAuthorize("hasRole('DOCTOR')")
    public DoctorResponse me(@AuthenticationPrincipal Doctor doctor) { return doctorService.findById(doctor.getId()); }

    @PutMapping("/me")
    @PreAuthorize("hasRole('DOCTOR')")
    public DoctorResponse updateMe(@AuthenticationPrincipal Doctor doctor,
                                   @Valid @RequestBody DoctorUpdateRequest request) {
        return doctorService.updateSelf(doctor, request);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public DoctorResponse create(@Valid @RequestBody DoctorCreateRequest request) {
        return doctorService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public DoctorResponse update(@PathVariable Long id, @Valid @RequestBody DoctorUpdateRequest request) {
        return doctorService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void deactivate(@PathVariable Long id) { doctorService.deactivate(id); }
}
