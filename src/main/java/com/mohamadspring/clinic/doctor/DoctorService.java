package com.mohamadspring.clinic.doctor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class DoctorService{

    private final DoctorRepository doctorRepository;

    public DoctorService(DoctorRepository doctorRepository){
        this.doctorRepository = doctorRepository;
    }

    public List<DoctorResponse> findAll(){
        return doctorRepository.findAll().stream().map(DoctorResponse::from).toList();
    }

    public Optional<DoctorResponse> findById(long id){
        return doctorRepository.findById(id).map(DoctorResponse::from);
    }

    @Transactional
    public DoctorResponse create(CreateDoctorRequest request){
        Doctor doctor = new Doctor(request.name(),request.specialty());
        return DoctorResponse.from(doctorRepository.save(doctor));
    }

    @Transactional
    public boolean deleteDoctor(long id){
        if(!doctorRepository.existsById(id)) return false;
        doctorRepository.deleteById(id);
        return true;
    }
}
