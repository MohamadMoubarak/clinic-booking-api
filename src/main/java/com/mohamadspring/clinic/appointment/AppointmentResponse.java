package com.mohamadspring.clinic.appointment;

import java.time.Instant;

public record AppointmentResponse(Long id, Long doctorId, Long patientId, String patientName, Instant startsAt, Instant endsAt) {
    public static AppointmentResponse from(Appointment appointment) {
        Long patientId = appointment.getPatient() == null ? null :
                appointment.getPatient().getId();
        return new AppointmentResponse(
                appointment.getId(),
                appointment.getDoctor().getId(),
                patientId,
                appointment.getPatientName(),
                appointment.getStartsAt(),
                appointment.getEndsAt()
        );

    }
}
