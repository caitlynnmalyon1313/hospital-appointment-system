package za.co.midlands.hospital.service;

import za.co.midlands.hospital.entity.Doctor;
import za.co.midlands.hospital.exception.ConflictException;
import za.co.midlands.hospital.exception.ResourceNotFoundException;
import za.co.midlands.hospital.repository.DoctorRepository;
import za.co.midlands.hospital.entity.Department;
import za.co.midlands.hospital.dto.DoctorRequest;
import za.co.midlands.hospital.repository.DepartmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import za.co.midlands.hospital.exception.ResourceNotFoundException;
import java.util.List;

@Service
@Transactional
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    public DoctorService(
            DoctorRepository doctorRepository,
            DepartmentRepository departmentRepository) {

        this.doctorRepository = doctorRepository;
        this.departmentRepository = departmentRepository;
    }
    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }
    public Doctor getDoctorById(Integer id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found."));
    }

    public Doctor createDoctor(DoctorRequest request) {

        if (doctorRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new ConflictException("A doctor with this email already exists.");
        }

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new RuntimeException("Department not found."));

        Doctor doctor = new Doctor();
        doctor.setFirstName(request.getFirstName());
        doctor.setLastName(request.getLastName());
        doctor.setEmail(request.getEmail());
        doctor.setPhone(request.getPhone());
        doctor.setSpecialisation(request.getSpecialisation());
        doctor.setDepartment(department);

        return doctorRepository.save(doctor);
    }
    public Doctor updateDoctor(Integer id, DoctorRequest request) {

        Doctor existingDoctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found."));

        doctorRepository.findByEmail(request.getEmail())
                .filter(existing -> !existing.getDoctorId().equals(id))
                .ifPresent(existing -> {
                    throw new ConflictException("A doctor with this email already exists.");
                });

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new RuntimeException("Department not found."));

        existingDoctor.setFirstName(request.getFirstName());
        existingDoctor.setLastName(request.getLastName());
        existingDoctor.setEmail(request.getEmail());
        existingDoctor.setPhone(request.getPhone());
        existingDoctor.setSpecialisation(request.getSpecialisation());
        existingDoctor.setDepartment(department);

        return doctorRepository.save(existingDoctor);

    }

    public void deleteDoctor(Integer id) {
        doctorRepository.deleteById(id);
    }
}