package za.co.midlands.hospital.repository;

import za.co.midlands.hospital.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppointmentRepository
        extends JpaRepository<Appointment, Integer> {

    List<Appointment> findByPatientPatientId(Integer patientId);

    List<Appointment> findByDoctorDoctorId(Integer doctorId);

    List<Appointment> findByStatus(String status);
}
