package com.hospital.hms.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "medical_records")
public class MedicalRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(nullable = false, length = 80)
    private String recordType;

    @Column(nullable = false, length = 4000)
    private String description;

    @Column(nullable = false, updatable = false)
    private LocalDateTime recordDate;

    @Column(nullable = false)
    private boolean active = true;

    protected MedicalRecord() {
    }

    public MedicalRecord(Patient patient, Doctor doctor, String title, String recordType, String description) {
        this.patient = patient;
        this.doctor = doctor;
        this.title = title;
        this.recordType = recordType;
        this.description = description;
        this.active = true;
    }

    @PrePersist
    protected void onCreate() {
        if (recordDate == null) recordDate = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Patient getPatient() { return patient; }
    public Doctor getDoctor() { return doctor; }
    public String getTitle() { return title; }
    public String getRecordType() { return recordType; }
    public String getDescription() { return description; }
    public LocalDateTime getRecordDate() { return recordDate; }
    public boolean isActive() { return active; }
    public void setTitle(String title) { this.title = title; }
    public void setRecordType(String recordType) { this.recordType = recordType; }
    public void setDescription(String description) { this.description = description; }
    public void setActive(boolean active) { this.active = active; }
}
