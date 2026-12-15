package za.co.midlands.hospital.controller;

import za.co.midlands.hospital.entity.Patient;
import za.co.midlands.hospital.service.PatientService;
import za.co.midlands.hospital.dto.PatientRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.RequestParam;
@RestController
@RequestMapping("/api/patients")
@CrossOrigin
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @GetMapping
    public List<Patient> getAllPatients() {
        return patientService.getAllPatients();
    }
    @GetMapping("/{id}")
    public ResponseEntity<Patient> getPatientById(@PathVariable Integer id) {
        Patient patient = patientService.getPatientById(id);
        return ResponseEntity.ok(patient);
    }
    @GetMapping("/search/first-name")
    public ResponseEntity<List<Patient>> searchPatientsByFirstName(
            @RequestParam String name) {

        return ResponseEntity.ok(
                patientService.searchPatientsByFirstName(name)
        );
    }

    @GetMapping("/search/last-name")
    public ResponseEntity<List<Patient>> searchPatientsByLastName(
            @RequestParam String name) {

        return ResponseEntity.ok(
                patientService.searchPatientsByLastName(name)
        );
    }
    @PostMapping
    public ResponseEntity<Patient> createPatient(
            @Valid @RequestBody PatientRequest request) {

        Patient patient = new Patient();
        patient.setFirstName(request.getFirstName());
        patient.setLastName(request.getLastName());
        patient.setDateOfBirth(request.getDateOfBirth());
        patient.setPhone(request.getPhone());
        patient.setEmail(request.getEmail());

        Patient savedPatient = patientService.createPatient(patient);

        return ResponseEntity.ok(savedPatient);

    }
    @PutMapping("/{id}")
    public ResponseEntity<Patient> updatePatient(
            @PathVariable Integer id,
            @Valid @RequestBody PatientRequest request) {

        Patient patient = new Patient();
        patient.setFirstName(request.getFirstName());
        patient.setLastName(request.getLastName());
        patient.setDateOfBirth(request.getDateOfBirth());
        patient.setPhone(request.getPhone());
        patient.setEmail(request.getEmail());

        Patient updatedPatient = patientService.updatePatient(id, patient);

        return ResponseEntity.ok(updatedPatient);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePatient(@PathVariable Integer id) {
        patientService.deletePatient(id);
        return ResponseEntity.noContent().build();
    }
}

