package com.mohamadspring.clinic.appointment;


import com.mohamadspring.clinic.auth.AppUser;
import com.mohamadspring.clinic.doctor.Doctor;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doctor_id")
    private Doctor doctor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id")
    private AppUser patient;

    private String patientName;
    private Instant startsAt;
    private Instant endsAt;

    protected Appointment() {}

    public Appointment(Doctor doctor, AppUser patient, String patientName, Instant startsAt, Instant endsAt){
        this.doctor = doctor;
        this.patient = patient;
        this.patientName = patientName;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
    }

    public Long getId() { return id; }
    public Doctor getDoctor() { return doctor; }
    public AppUser getPatient() { return patient; }
    public String getPatientName() { return patientName; }
    public Instant getStartsAt() { return startsAt; }
    public Instant getEndsAt() { return  endsAt; }
}
