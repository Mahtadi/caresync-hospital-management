package com.hospital.hms.config;

import com.hospital.hms.entity.Admin;
import com.hospital.hms.entity.Department;
import com.hospital.hms.entity.Doctor;
import com.hospital.hms.entity.Patient;
import com.hospital.hms.repository.DepartmentRepository;
import com.hospital.hms.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Configuration
public class DemoDataSeeder {
    @Bean
    CommandLineRunner seedDemoData(UserRepository users, DepartmentRepository departments,
                                   PasswordEncoder encoder,
                                   @Value("${app.seed.enabled:true}") boolean enabled) {
        return args -> {
            if (!enabled) return;

            Department cardiology = departments.findByNameIgnoreCase("Cardiology")
                    .orElseGet(() -> departments.save(new Department("Cardiology", "Heart and cardiovascular care.")));
            Department general = departments.findByNameIgnoreCase("General Medicine")
                    .orElseGet(() -> departments.save(new Department("General Medicine", "General health consultations.")));

            if (!users.existsByEmailIgnoreCase("admin@hospital.local")) {
                users.save(new Admin("System Administrator", "admin@hospital.local",
                        encoder.encode("Admin123!"), "01700000001"));
            }
            if (!users.existsByEmailIgnoreCase("doctor@hospital.local")) {
                users.save(new Doctor("Dr. Demo Doctor", "doctor@hospital.local",
                        encoder.encode("Doctor123!"), "01700000002", "Cardiologist",
                        "MBBS, FCPS", new BigDecimal("800.00"), cardiology));
            }
            if (!users.existsByEmailIgnoreCase("patient@hospital.local")) {
                users.save(new Patient("Demo Patient", "patient@hospital.local",
                        encoder.encode("Patient123!"), "01700000003",
                        LocalDate.of(2002, 5, 15), "Savar, Dhaka", "O+"));
            }
        };
    }
}
