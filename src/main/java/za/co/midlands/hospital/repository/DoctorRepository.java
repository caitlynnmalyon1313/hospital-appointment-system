package za.co.midlands.hospital.repository;

import za.co.midlands.hospital.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorRepository
        extends JpaRepository<Doctor, Integer> {

    Optional<Doctor> findByEmail(String email);

    List<Doctor> findByDepartmentDepartmentId(Integer departmentId);

    List<Doctor> findBySpecialisation(String specialisation);
    List<Doctor> findByFirstNameContainingIgnoreCase(String firstName);

    List<Doctor> findByLastNameContainingIgnoreCase(String lastName);
}
