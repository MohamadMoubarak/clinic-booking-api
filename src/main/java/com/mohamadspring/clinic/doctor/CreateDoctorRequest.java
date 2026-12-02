package com.mohamadspring.clinic.doctor;


import jakarta.validation.constraints.*;

public record CreateDoctorRequest(@NotBlank @Size(max=100) String name, @NotBlank @Size(max=100) String specialty) {}