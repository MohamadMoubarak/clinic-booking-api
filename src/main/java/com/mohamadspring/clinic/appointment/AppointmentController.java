package com.mohamadspring.clinic.appointment;

import com.mohamadspring.clinic.auth.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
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
    public ResponseEntity<AppointmentResponse> book(@Valid @RequestBody CreateAppointmentRequest request, @AuthenticationPrincipal Jwt jwt) {
        AppointmentResponse appointment = appointmentService.book(request, CurrentUser.from(jwt));
        return ResponseEntity.created(URI.create("/api/appointments/" + appointment.id())).body(appointment);
    }

    @GetMapping("/mine")
    public List<AppointmentResponse> findMine(@AuthenticationPrincipal Jwt jwt){
        return appointmentService.findMine(CurrentUser.from(jwt));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppointmentResponse> findById(@PathVariable long id, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.of(appointmentService.findById(id, CurrentUser.from(jwt)));
    }

    @GetMapping
    public List<AppointmentResponse> findByDoctor(@RequestParam long doctorId, @AuthenticationPrincipal Jwt jwt) {
        return appointmentService.findByDoctor(doctorId, CurrentUser.from(jwt));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable long id, @AuthenticationPrincipal Jwt jwt){
        return appointmentService.deleteAppointmentById(id, CurrentUser.from(jwt)) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
