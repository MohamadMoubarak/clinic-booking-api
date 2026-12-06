package com.mohamadspring.clinic.appointment;

import java.time.Instant;

public record AppointmentResponse(Long id, Long doctorId, String patientName, Instant startsAt, Instant endsAt) {
    public static AppointmentResponse from(Appointment appointment) {
        return new AppointmentResponse(
                appointment.getId(),
                appointment.getDoctor().getId(),
                appointment.getPatientName(),
                appointment.getStartsAt(),
                appointment.getEndsAt()
        );

    }
}
