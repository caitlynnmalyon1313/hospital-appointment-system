package za.co.midlands.hospital.service;

import za.co.midlands.hospital.entity.Doctor;
import za.co.midlands.hospital.repository.DoctorRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DoctorService {

    private final DoctorRepository doctorRepository;

    public DoctorService(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    public Doctor createDoctor(Doctor doctor) {

        if (doctor.getEmail() != null &&
                doctorRepository.findByEmail(doctor.getEmail()).isPresent()) {

            throw new RuntimeException("A doctor with this email already exists.");
        }

        return doctorRepository.save(doctor);
    }

    public Doctor updateDoctor(Integer id, Doctor updatedDoctor) {

        Doctor existingDoctor = doctorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        if (updatedDoctor.getEmail() != null &&
                doctorRepository.findByEmail(updatedDoctor.getEmail())
                        .filter(existing -> !existing.getDoctorId().equals(id))
                        .isPresent()) {

            throw new RuntimeException("A doctor with this email already exists.");
        }

        existingDoctor.setFirstName(updatedDoctor.getFirstName());
        existingDoctor.setLastName(updatedDoctor.getLastName());
        existingDoctor.setEmail(updatedDoctor.getEmail());
        existingDoctor.setPhone(updatedDoctor.getPhone());
        existingDoctor.setSpecialisation(updatedDoctor.getSpecialisation());
        existingDoctor.setDepartment(updatedDoctor.getDepartment());

        return doctorRepository.save(existingDoctor);
    }

    public void deleteDoctor(Integer id) {
        doctorRepository.deleteById(id);
    }
}