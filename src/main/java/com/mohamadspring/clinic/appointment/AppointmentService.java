package com.mohamadspring.clinic.appointment;


import com.mohamadspring.clinic.common.NotFoundException;
import com.mohamadspring.clinic.doctor.Doctor;
import com.mohamadspring.clinic.doctor.DoctorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class AppointmentService {

    private static final Duration SLOT_LENGTH = Duration.ofMinutes(30);

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;

    public AppointmentService(AppointmentRepository appointmentRepository, DoctorRepository doctorRepository){
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
    }

    @Transactional
    public AppointmentResponse book(CreateAppointmentRequest request) {
        Doctor doctor = doctorRepository.findById(request.doctorId()).orElseThrow(() -> new NotFoundException("Doctor " + request.doctorId() + " was not found"));

        Instant startsAt = request.startsAt().toInstant();
        Instant endsAt = startsAt.plus(SLOT_LENGTH);

        if(appointmentRepository.existsOverlapping(doctor.getId(), startsAt, endsAt)){
            throw new SlotUnavailableException();
        }

        Appointment appointment = new Appointment(doctor, request.patientName(), startsAt, endsAt);
        return AppointmentResponse.from(appointmentRepository.save(appointment));
    }

    public Optional<AppointmentResponse> findById(long id) {
        return appointmentRepository.findById(id).map(AppointmentResponse::from);
    }

    public List<AppointmentResponse> findByDoctor(long doctorId) {
        return appointmentRepository.findByDoctorIdOrderByStartsAt(doctorId).stream().map(AppointmentResponse::from).toList();
    }
    @Transactional
    public boolean deleteAppointmentById(long id){
        if(!appointmentRepository.existsById(id)) return false;
        appointmentRepository.deleteById(id);
        return true;
    }
}
