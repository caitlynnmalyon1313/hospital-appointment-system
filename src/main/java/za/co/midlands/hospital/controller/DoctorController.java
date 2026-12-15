package za.co.midlands.hospital.controller;

import za.co.midlands.hospital.entity.Doctor;
import za.co.midlands.hospital.service.DoctorService;
import jakarta.validation.Valid;
import za.co.midlands.hospital.dto.DoctorRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;
import za.co.midlands.hospital.entity.Appointment;
@RestController
@RequestMapping("/api/doctors")
@CrossOrigin
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @GetMapping
    public List<Doctor> getAllDoctors() {
        return doctorService.getAllDoctors();
    }
    @GetMapping("/{id}")
    public ResponseEntity<Doctor> getDoctorById(@PathVariable Integer id) {
        Doctor doctor = doctorService.getDoctorById(id);
        return ResponseEntity.ok(doctor);
    }
    @GetMapping("/search/first-name")
    public ResponseEntity<List<Doctor>> searchDoctorsByFirstName(
            @RequestParam String name) {

        return ResponseEntity.ok(
                doctorService.searchDoctorsByFirstName(name)
        );
    }

    @GetMapping("/search/last-name")
    public ResponseEntity<List<Doctor>> searchDoctorsByLastName(
            @RequestParam String name) {

        return ResponseEntity.ok(
                doctorService.searchDoctorsByLastName(name)
        );
    }
    @GetMapping("/{id}/availability")
    public ResponseEntity<List<Appointment>> getDoctorAvailability(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                doctorService.getDoctorAvailability(id)
        );
    }
    @GetMapping("/reports/count-by-department/{departmentId}")
    public ResponseEntity<Long> countDoctorsByDepartment(
            @PathVariable Integer departmentId) {

        return ResponseEntity.ok(
                doctorService.countDoctorsByDepartment(departmentId)
        );
    }
    @PostMapping
    public ResponseEntity<Doctor> createDoctor(
            @Valid @RequestBody DoctorRequest request) {

        Doctor savedDoctor = doctorService.createDoctor(request);

        return ResponseEntity.ok(savedDoctor);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Doctor> updateDoctor(
            @PathVariable Integer id,
            @Valid @RequestBody DoctorRequest request) {

        Doctor updatedDoctor = doctorService.updateDoctor(id, request);

        return ResponseEntity.ok(updatedDoctor);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDoctor(@PathVariable Integer id) {
        doctorService.deleteDoctor(id);
        return ResponseEntity.noContent().build();
    }
}
