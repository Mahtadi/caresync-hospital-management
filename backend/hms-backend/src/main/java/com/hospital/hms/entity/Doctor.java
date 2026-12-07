package com.hospital.hms.entity;

import com.hospital.hms.domain.Role;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "doctors")
public class Doctor extends User {
    @Column(nullable = false, length = 120)
    private String specialization;

    @Column(length = 160)
    private String qualification;

    @Column(precision = 10, scale = 2)
    private BigDecimal consultationFee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    protected Doctor() {
    }

    public Doctor(String fullName, String email, String password, String phone,
                  String specialization, String qualification, BigDecimal consultationFee,
                  Department department) {
        super(fullName, email, password, phone);
        this.specialization = specialization;
        this.qualification = qualification;
        this.consultationFee = consultationFee;
        this.department = department;
    }

    @Override
    @Transient
    public Role getRole() { return Role.DOCTOR; }

    public String getSpecialization() { return specialization; }
    public String getQualification() { return qualification; }
    public BigDecimal getConsultationFee() { return consultationFee; }
    public Department getDepartment() { return department; }

    public void setSpecialization(String specialization) { this.specialization = specialization; }
    public void setQualification(String qualification) { this.qualification = qualification; }
    public void setConsultationFee(BigDecimal consultationFee) { this.consultationFee = consultationFee; }
    public void setDepartment(Department department) { this.department = department; }
}
