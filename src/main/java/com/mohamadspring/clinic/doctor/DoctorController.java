package com.mohamadspring.clinic.doctor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {
    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService){
        this.doctorService = doctorService;
    }

    @GetMapping
    public List<Doctor> findAll(){
        return doctorService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Doctor> findById(@PathVariable long id){
        return ResponseEntity.of(doctorService.findById(id));
    }

    @PostMapping
    public ResponseEntity<Doctor> create(@RequestBody CreateDoctorRequest request) {
        Doctor doctor = doctorService.create(request);
        return ResponseEntity.created(URI.create("/api/doctors/" + doctor.id())).body(doctor);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Doctor> deletebyId(@PathVariable long id){
        return doctorService.deleteDoctor(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

}
