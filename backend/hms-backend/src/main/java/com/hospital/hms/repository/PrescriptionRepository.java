package com.hospital.hms.repository;

import com.hospital.hms.entity.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    List<Prescription> findByPatient_IdAndActiveTrueOrderByIssuedAtDesc(Long patientId);
    List<Prescription> findByDoctor_IdAndActiveTrueOrderByIssuedAtDesc(Long doctorId);
    List<Prescription> findByActiveTrueOrderByIssuedAtDesc();
}
