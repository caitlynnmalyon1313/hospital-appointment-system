package za.co.midlands.hospital.controller;

import za.co.midlands.hospital.entity.Appointment;
import za.co.midlands.hospital.service.AppointmentService;
import jakarta.validation.Valid;
import za.co.midlands.hospital.dto.AppointmentRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import org.springframework.web.bind.annotation.RequestParam;
@RestController
@RequestMapping("/api/appointments")
@CrossOrigin
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }
    @GetMapping
    public ResponseEntity<List<Appointment>> getAllAppointments() {
        return ResponseEntity.ok(appointmentService.getAllAppointments());
    }
    @GetMapping("/{id}")
    public ResponseEntity<Appointment> getAppointmentById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                appointmentService.getAppointmentById(id)
        );
    }
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<Appointment>> getAppointmentsByPatient(
            @PathVariable Integer patientId) {

        return ResponseEntity.ok(
                appointmentService.getAppointmentsByPatient(patientId)
        );
    }
    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<Appointment>> getAppointmentsByDoctor(
            @PathVariable Integer doctorId) {

        return ResponseEntity.ok(
                appointmentService.getAppointmentsByDoctor(doctorId)
        );
    }
    @GetMapping("/reports/count-by-status")
    public ResponseEntity<Long> countAppointmentsByStatus(
            @RequestParam String status) {

        return ResponseEntity.ok(
                appointmentService.countAppointmentsByStatus(status)
        );
    }
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Appointment>> getAppointmentsByStatus(
            @PathVariable String status) {

        return ResponseEntity.ok(
                appointmentService.getAppointmentsByStatus(status)
        );
    }

    @PostMapping
    public ResponseEntity<Appointment> createAppointment(
            @Valid @RequestBody AppointmentRequest request) {

        Appointment savedAppointment =
                appointmentService.createAppointment(request);

        return ResponseEntity.ok(savedAppointment);
    }
    @PutMapping("/{id}")
    public ResponseEntity<Appointment> updateAppointment(
            @PathVariable Integer id,
            @Valid @RequestBody AppointmentRequest request) {

        Appointment updatedAppointment =
                appointmentService.updateAppointment(id, request);

        return ResponseEntity.ok(updatedAppointment);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAppointment(
            @PathVariable Integer id) {

        appointmentService.deleteAppointment(id);

        return ResponseEntity.noContent().build();
    }
}
