package com.hospital.hms.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "prescriptions")
public class Prescription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "appointment_id", nullable = false)
    private Appointment appointment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @Column(nullable = false, length = 180)
    private String medication;

    @Column(nullable = false, length = 180)
    private String dosage;

    @Column(length = 1000)
    private String instructions;

    @Column(nullable = false, updatable = false)
    private LocalDateTime issuedAt;

    @Column(nullable = false)
    private boolean active = true;

    protected Prescription() {
    }

    public Prescription(Appointment appointment, String medication, String dosage, String instructions) {
        this.appointment = appointment;
        this.patient = appointment.getPatient();
        this.doctor = appointment.getDoctor();
        this.medication = medication;
        this.dosage = dosage;
        this.instructions = instructions;
        this.active = true;
    }

    @PrePersist
    protected void onCreate() {
        if (issuedAt == null) issuedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Appointment getAppointment() { return appointment; }
    public Patient getPatient() { return patient; }
    public Doctor getDoctor() { return doctor; }
    public String getMedication() { return medication; }
    public String getDosage() { return dosage; }
    public String getInstructions() { return instructions; }
    public LocalDateTime getIssuedAt() { return issuedAt; }
    public boolean isActive() { return active; }
    public void setMedication(String medication) { this.medication = medication; }
    public void setDosage(String dosage) { this.dosage = dosage; }
    public void setInstructions(String instructions) { this.instructions = instructions; }
    public void setActive(boolean active) { this.active = active; }
}
