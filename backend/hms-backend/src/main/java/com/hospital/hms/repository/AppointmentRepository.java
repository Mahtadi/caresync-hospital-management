package com.hospital.hms.repository;

import com.hospital.hms.domain.AppointmentStatus;
import com.hospital.hms.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByPatient_IdOrderByAppointmentTimeDesc(Long patientId);
    List<Appointment> findByDoctor_IdOrderByAppointmentTimeDesc(Long doctorId);
    boolean existsByDoctor_IdAndAppointmentTimeBetweenAndStatusIn(Long doctorId, LocalDateTime start,
                                                                   LocalDateTime end, Collection<AppointmentStatus> statuses);
    boolean existsByPatient_IdAndAppointmentTimeBetweenAndStatusIn(Long patientId, LocalDateTime start,
                                                                    LocalDateTime end, Collection<AppointmentStatus> statuses);
    boolean existsByDoctor_IdAndPatient_IdAndStatusIn(Long doctorId, Long patientId,
                                                       Collection<AppointmentStatus> statuses);
    long countByStatus(AppointmentStatus status);
}
