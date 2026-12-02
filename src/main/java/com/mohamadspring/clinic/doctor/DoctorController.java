package com.mohamadspring.clinic.doctor;

import jakarta.validation.Valid;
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
    public List<DoctorResponse> findAll(){
        return doctorService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<DoctorResponse> findById(@PathVariable long id){
        return ResponseEntity.of(doctorService.findById(id));
    }

    @PostMapping
    public ResponseEntity<DoctorResponse> create(@Valid @RequestBody CreateDoctorRequest request) {
        DoctorResponse doctor = doctorService.create(request);
        return ResponseEntity.created(URI.create("/api/doctors/" + doctor.id())).body(doctor);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable long id){
        return doctorService.deleteDoctor(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

}
