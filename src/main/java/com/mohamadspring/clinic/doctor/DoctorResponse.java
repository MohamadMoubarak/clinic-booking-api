package com.mohamadspring.clinic.doctor;

public record DoctorResponse(Long id, String name,String specialty) {

    public static DoctorResponse from(Doctor doctor){
        return new DoctorResponse(doctor.getId(), doctor.getName(), doctor.getSpecialty());
    }
}
