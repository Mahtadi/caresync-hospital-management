package com.hospital.hms.service;

import com.hospital.hms.dto.Dtos.*;
import com.hospital.hms.entity.Department;
import com.hospital.hms.exception.ResourceNotFoundException;
import com.hospital.hms.repository.DepartmentRepository;
import com.hospital.hms.repository.DoctorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DepartmentService {
    private final DepartmentRepository departmentRepository;
    private final DoctorRepository doctorRepository;

    public DepartmentService(DepartmentRepository departmentRepository, DoctorRepository doctorRepository) {
        this.departmentRepository = departmentRepository;
        this.doctorRepository = doctorRepository;
    }

    public List<DepartmentResponse> findAll() {
        return departmentRepository.findAll().stream().filter(Department::isActive)
                .map(DtoMapper::department).toList();
    }

    @Transactional
    public DepartmentResponse create(DepartmentRequest request) {
        if (departmentRepository.existsByNameIgnoreCase(request.name())) {
            throw new IllegalArgumentException("A department with this name already exists.");
        }
        return DtoMapper.department(departmentRepository.save(new Department(request.name().trim(), request.description())));
    }

    @Transactional
    public DepartmentResponse update(Long id, DepartmentRequest request) {
        Department department = getDepartment(id);
        department.setName(request.name().trim());
        department.setDescription(request.description());
        return DtoMapper.department(departmentRepository.save(department));
    }

    @Transactional
    public void deactivate(Long id) {
        Department department = getDepartment(id);
        boolean hasActiveDoctors = doctorRepository.findAll().stream()
                .anyMatch(doctor -> doctor.isActive() && doctor.getDepartment() != null
                        && doctor.getDepartment().getId().equals(id));
        if (hasActiveDoctors) {
            throw new IllegalArgumentException("Move or deactivate doctors in this department before deleting it.");
        }
        department.setActive(false);
        departmentRepository.save(department);
    }

    private Department getDepartment(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id " + id));
    }
}
