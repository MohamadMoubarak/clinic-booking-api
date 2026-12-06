package com.mohamadspring.clinic.appointment;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService){
        this.appointmentService = appointmentService;
    }

    @PostMapping
    public ResponseEntity<AppointmentResponse> book(@Valid @RequestBody CreateAppointmentRequest request) {
        AppointmentResponse appointment = appointmentService.book(request);
        return ResponseEntity.created(URI.create("/api/appointments/" + appointment.id())).body(appointment);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppointmentResponse> findById(@PathVariable long id) {
        return ResponseEntity.of(appointmentService.findById(id));
    }

    @GetMapping
    public List<AppointmentResponse> findByDoctor(@RequestParam long doctorId) {
        return appointmentService.findByDoctor(doctorId);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable long id){
        return appointmentService.deleteAppointmentById(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
