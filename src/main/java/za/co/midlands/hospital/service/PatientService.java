package za.co.midlands.hospital.service;

import za.co.midlands.hospital.entity.Patient;
import za.co.midlands.hospital.exception.ConflictException;
import za.co.midlands.hospital.repository.PatientRepository;
import za.co.midlands.hospital.exception.ConflictException;
import org.springframework.stereotype.Service;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import za.co.midlands.hospital.exception.ResourceNotFoundException;
import java.util.List;

@Service
@Transactional
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }
    public Patient getPatientById(Integer id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
    }
    public List<Patient> searchPatientsByFirstName(String firstName) {
        return patientRepository
                .findByFirstNameContainingIgnoreCase(firstName);
    }

    public List<Patient> searchPatientsByLastName(String lastName) {
        return patientRepository
                .findByLastNameContainingIgnoreCase(lastName);
    }
    public Patient createPatient(Patient patient) {

        if (patient.getEmail() != null &&
                patientRepository.findByEmail(patient.getEmail()).isPresent()) {

            throw new ConflictException("A patient with this email already exists.");
        }

        return patientRepository.save(patient);
    }

    public Patient updatePatient(Integer id, Patient updatedPatient) {

        Patient existingPatient = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));

        if (updatedPatient.getEmail() != null &&
                patientRepository.findByEmail(updatedPatient.getEmail())
                        .filter(patient -> !patient.getPatientId().equals(id))
                        .isPresent()) {

            throw new ConflictException("A patient with this email already exists.");
        }

        existingPatient.setFirstName(updatedPatient.getFirstName());
        existingPatient.setLastName(updatedPatient.getLastName());
        existingPatient.setDateOfBirth(updatedPatient.getDateOfBirth());
        existingPatient.setPhone(updatedPatient.getPhone());
        existingPatient.setEmail(updatedPatient.getEmail());

        return patientRepository.save(existingPatient);
    }

    public void deletePatient(Integer id) {
        patientRepository.deleteById(id);
    }
}
