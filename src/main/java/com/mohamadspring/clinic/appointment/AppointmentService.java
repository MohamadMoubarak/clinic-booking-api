package com.mohamadspring.clinic.appointment;


import com.mohamadspring.clinic.auth.AppUser;
import com.mohamadspring.clinic.auth.AppUserRepository;
import com.mohamadspring.clinic.auth.CurrentUser;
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
    private final AppUserRepository userRepository;

    public AppointmentService(AppointmentRepository appointmentRepository, DoctorRepository doctorRepository, AppUserRepository userRepository){
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public AppointmentResponse book(CreateAppointmentRequest request, CurrentUser user){
        Doctor doctor = doctorRepository.findById(request.doctorId())
                .orElseThrow(() -> new NotFoundException("Doctor " + request.doctorId() + " was not found"));

        Instant startsAt = request.startsAt().toInstant();
        Instant endsAt = startsAt.plus(SLOT_LENGTH);

        if(appointmentRepository.existsOverlapping(doctor.getId(), startsAt, endsAt)){
            throw new SlotUnavailableException();
        }

        AppUser patient = userRepository.getReferenceById(user.id());
        Appointment appointment = new Appointment(doctor, patient, request.patientName(), startsAt, endsAt);

        return AppointmentResponse.from(appointmentRepository.save(appointment));
    }

    public Optional<AppointmentResponse> findById(long id, CurrentUser user) {
        return findVisible(id, user).map(AppointmentResponse::from);
    }

    public List<AppointmentResponse> findByDoctor(long doctorId, CurrentUser user){
        List<Appointment> appointments = user.admin()
                ? appointmentRepository.findByDoctorIdOrderByStartsAt(doctorId)
                :
                appointmentRepository.findByDoctorIdAndPatientIdOrderByStartsAt(doctorId, user.id());
        return appointments.stream().map(AppointmentResponse::from).toList();
    }

    public List<AppointmentResponse> findMine(CurrentUser user) {
        return appointmentRepository.findByPatientIdOrderByStartsAt(user.id()).stream()
                .map(AppointmentResponse::from)
                .toList();
    }

    @Transactional
    public boolean deleteAppointmentById(long id, CurrentUser user){
        Optional<Appointment> appointment = findVisible(id, user);
        appointment.ifPresent(appointmentRepository::delete);
        return appointment.isPresent();
    }

    private Optional<Appointment> findVisible(long id, CurrentUser user){
        return user.admin()
                ? appointmentRepository.findById(id)
                : appointmentRepository.findByIdAndPatientId(id, user.id());
    }
}
