package com.hospital.hms.entity;

import com.hospital.hms.domain.Role;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity
@Table(name = "admins")
public class Admin extends User {
    protected Admin() {
    }

    public Admin(String fullName, String email, String password, String phone) {
        super(fullName, email, password, phone);
    }

    @Override
    @Transient
    public Role getRole() { return Role.ADMIN; }
}
