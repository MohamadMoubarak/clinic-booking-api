package com.mohamadspring.clinic.appointment;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;

public record CreateAppointmentRequest(
        @NotNull Long doctorId,
        @NotBlank @Size(max = 100) String patientName,
        @NotNull @Future OffsetDateTime startsAt
) {}
