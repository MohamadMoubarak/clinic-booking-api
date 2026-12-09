package com.mohamadspring.clinic.appointment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    @Query("""
            select count(a) > 0 from Appointment a
            where a.doctor.id = :doctorId
            and a.startsAt < :endsAt
            and a.endsAt > :startsAt
            """)
    boolean existsOverlapping(Long doctorId, Instant startsAt, Instant endsAt);

    List<Appointment> findByDoctorIdOrderByStartsAt(Long doctorId);

    List<Appointment> findByDoctorIdAndPatientIdOrderByStartsAt(Long doctorId, Long patientId);

    List<Appointment> findByPatientIdOrderByStartsAt(Long patientId);

    Optional<Appointment> findByIdAndPatientId(Long id, Long patientId);
}
