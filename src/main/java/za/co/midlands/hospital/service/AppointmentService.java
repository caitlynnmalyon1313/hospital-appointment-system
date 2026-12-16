package za.co.midlands.hospital.service;

import za.co.midlands.hospital.entity.Appointment;
import za.co.midlands.hospital.exception.ConflictException;
import za.co.midlands.hospital.exception.ResourceNotFoundException;
import za.co.midlands.hospital.repository.AppointmentRepository;
import za.co.midlands.hospital.dto.AppointmentRequest;
import za.co.midlands.hospital.entity.Patient;
import za.co.midlands.hospital.entity.Doctor;
import za.co.midlands.hospital.repository.PatientRepository;
import za.co.midlands.hospital.repository.DoctorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import za.co.midlands.hospital.exception.ResourceNotFoundException;
import za.co.midlands.hospital.exception.ConflictException;
import java.util.List;

@Service
@Transactional
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository) {

        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
    }


    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    public Appointment getAppointmentById(Integer id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
    }
    public List<Appointment> getAppointmentsByPatient(Integer patientId) {

        if (!patientRepository.existsById(patientId)) {
            throw new ResourceNotFoundException("Patient not found.");
        }

        return appointmentRepository.findByPatientPatientId(patientId);
    }
    public List<Appointment> getAppointmentsByDoctor(Integer doctorId) {

        if (!doctorRepository.existsById(doctorId)) {
            throw new ResourceNotFoundException("Doctor not found.");
        }

        return appointmentRepository.findByDoctorDoctorId(doctorId);
    }

    public long countAppointmentsByStatus(String status) {
        return appointmentRepository.countByStatus(status);
    }
    public List<Appointment> getAppointmentsByStatus(String status) {
        return appointmentRepository.findByStatus(status);
    }
    public Appointment createAppointment(AppointmentRequest request) {

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new RuntimeException("Patient not found."));

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Doctor not found."));

        boolean conflict = appointmentRepository
                .existsByDoctorDoctorIdAndAppointmentDateTime(
                        doctor.getDoctorId(),
                        request.getAppointmentDateTime()
                );

        if (conflict) {
            throw new ConflictException(
                    "This doctor already has an appointment at this time."
            );
        }

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDateTime(request.getAppointmentDateTime());
        appointment.setStatus(request.getStatus());
        appointment.setReason(request.getReason());

        return appointmentRepository.save(appointment);
    }

    public Appointment updateAppointment(Integer id, AppointmentRequest request) {

        Appointment existingAppointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found."));

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new RuntimeException("Patient not found."));

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Doctor not found."));

        boolean conflict = appointmentRepository
                .existsByDoctorDoctorIdAndAppointmentDateTimeAndAppointmentIdNot(
                        doctor.getDoctorId(),
                        request.getAppointmentDateTime(),
                        id
                );

        if (conflict) {
            throw new ConflictException(
                    "This doctor already has an appointment at this time."
            );
        }

        String currentStatus = existingAppointment.getStatus();
        String newStatus = request.getStatus();

        if (!isValidStatusTransition(currentStatus, newStatus)) {
            throw new RuntimeException(
                    "Invalid appointment status transition: "
                            + currentStatus + " to " + newStatus
            );
        }

        existingAppointment.setPatient(patient);
        existingAppointment.setDoctor(doctor);
        existingAppointment.setAppointmentDateTime(request.getAppointmentDateTime());
        existingAppointment.setReason(request.getReason());
        existingAppointment.setStatus(newStatus);

        return appointmentRepository.save(existingAppointment);
    }

    public void deleteAppointment(Integer id) {
        appointmentRepository.deleteById(id);
    }

    private boolean isValidStatusTransition(String currentStatus, String newStatus) {
        if (currentStatus.equals(newStatus)) {
            return true;
        }

        return switch (currentStatus) {
            case "SCHEDULED", "BOOKED" -> newStatus.equals("CONFIRMED") || newStatus.equals("CANCELLED");

            case "CONFIRMED" -> newStatus.equals("COMPLETED") || newStatus.equals("CANCELLED");

            default -> false;
        };
    }
}


