package za.co.midlands.hospital.service;

import za.co.midlands.hospital.entity.Appointment;
import za.co.midlands.hospital.repository.AppointmentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;

    public AppointmentService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    public Appointment getAppointmentById(Integer id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));
    }

    public Appointment createAppointment(Appointment appointment) {

        Integer doctorId = appointment.getDoctor().getDoctorId();

        boolean conflict = appointmentRepository
                .existsByDoctorDoctorIdAndAppointmentDateTime(
                        doctorId,
                        appointment.getAppointmentDateTime()
                );

        if (conflict) {
            throw new RuntimeException(
                    "This doctor already has an appointment at this time."
            );
        }

        return appointmentRepository.save(appointment);
    }
    public Appointment updateAppointment(Integer id, Appointment updatedAppointment) {

        Appointment existingAppointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        Integer doctorId = updatedAppointment.getDoctor().getDoctorId();

        boolean conflict = appointmentRepository
                .existsByDoctorDoctorIdAndAppointmentDateTimeAndAppointmentIdNot(
                        doctorId,
                        updatedAppointment.getAppointmentDateTime(),
                        id
                );

        if (conflict) {
            throw new RuntimeException(
                    "This doctor already has an appointment at this time."
            );
        }

        existingAppointment.setPatient(updatedAppointment.getPatient());
        existingAppointment.setDoctor(updatedAppointment.getDoctor());
        existingAppointment.setAppointmentDateTime(updatedAppointment.getAppointmentDateTime());
        existingAppointment.setReason(updatedAppointment.getReason());
        String currentStatus = existingAppointment.getStatus();
        String newStatus = updatedAppointment.getStatus();

        if (!isValidStatusTransition(currentStatus, newStatus)) {
            throw new RuntimeException(
                    "Invalid appointment status transition: "
                            + currentStatus + " to " + newStatus
            );
        }

        existingAppointment.setStatus(newStatus);

        return appointmentRepository.save(existingAppointment);
    }
        public void deleteAppointment (Integer id){
            appointmentRepository.deleteById(id);
        }
    private boolean isValidStatusTransition(String currentStatus, String newStatus) {

        if (currentStatus.equals(newStatus)) {
            return true;
        }

        return switch (currentStatus) {
            case "BOOKED" -> newStatus.equals("CONFIRMED") ||
                    newStatus.equals("CANCELLED");

            case "CONFIRMED" -> newStatus.equals("COMPLETED") ||
                    newStatus.equals("CANCELLED");

            default -> false;
        };
    }
    }


