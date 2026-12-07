package com.hospital.hms.entity;

import com.hospital.hms.domain.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import java.time.LocalDate;

@Entity
@Table(name = "patients")
public class Patient extends User {
    private LocalDate dateOfBirth;

    @Column(length = 300)
    private String address;

    @Column(length = 8)
    private String bloodGroup;

    protected Patient() {
    }

    public Patient(String fullName, String email, String password, String phone,
                   LocalDate dateOfBirth, String address, String bloodGroup) {
        super(fullName, email, password, phone);
        this.dateOfBirth = dateOfBirth;
        this.address = address;
        this.bloodGroup = bloodGroup;
    }

    @Override
    @Transient
    public Role getRole() { return Role.PATIENT; }

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public String getAddress() { return address; }
    public String getBloodGroup() { return bloodGroup; }

    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public void setAddress(String address) { this.address = address; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }
}
