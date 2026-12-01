package com.mohamadspring.clinic.doctor;

import org.springframework.stereotype.Service;


import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class DoctorService {
    private final Map<Long, Doctor> doctors = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public List<Doctor> findAll(){
        return List.copyOf(doctors.values());
    }

    public Optional<Doctor> findById(long id){
        return Optional.ofNullable(doctors.get(id));
    }

    public Doctor create(CreateDoctorRequest request){
        long id = nextId.getAndIncrement();
        Doctor doctor = new Doctor(id, request.name(), request.specialty());
        doctors.put(id, doctor);
        return doctor;
    }

    public boolean deleteDoctor(long id){
        return doctors.remove(id) != null;
    }

}
