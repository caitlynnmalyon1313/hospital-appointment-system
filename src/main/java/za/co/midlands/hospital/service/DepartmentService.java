package za.co.midlands.hospital.service;

import za.co.midlands.hospital.entity.Department;
import za.co.midlands.hospital.repository.DepartmentRepository;
import za.co.midlands.hospital.exception.ConflictException;
import za.co.midlands.hospital.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    public DepartmentService(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }
    public List<Department> searchDepartments(String name) {
        return departmentRepository
                .findByDepartmentNameContainingIgnoreCase(name);
    }

    public Department createDepartment(Department department) {

        if (departmentRepository
                .findByDepartmentName(department.getDepartmentName()).isPresent()) {

            throw new ConflictException("This department already exists.");
        }

        return departmentRepository.save(department);
    }
    public Department getDepartmentById(Integer id) {
        return departmentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Department not found"));
    }

    public Department updateDepartment(Integer id, Department updatedDepartment) {

        Department existingDepartment = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));

        departmentRepository.findByDepartmentName(updatedDepartment.getDepartmentName())
                .filter(existing -> !existing.getDepartmentId().equals(id))
                .ifPresent(existing -> {
                    throw new ConflictException("This department already exists.");
                });

        existingDepartment.setDepartmentName(updatedDepartment.getDepartmentName());
        existingDepartment.setDescription(updatedDepartment.getDescription());
        existingDepartment.setLocation(updatedDepartment.getLocation());

        return departmentRepository.save(existingDepartment);
    }

    public void deleteDepartment(Integer id) {
        departmentRepository.deleteById(id);
    }
}
