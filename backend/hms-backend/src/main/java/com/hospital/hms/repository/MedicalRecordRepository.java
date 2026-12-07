package com.hospital.hms.repository;

import com.hospital.hms.entity.MedicalRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {
    List<MedicalRecord> findByPatient_IdAndActiveTrueOrderByRecordDateDesc(Long patientId);
    List<MedicalRecord> findByDoctor_IdAndActiveTrueOrderByRecordDateDesc(Long doctorId);
    List<MedicalRecord> findByActiveTrueOrderByRecordDateDesc();
}
