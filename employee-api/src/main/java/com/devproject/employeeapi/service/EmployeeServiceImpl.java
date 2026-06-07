package com.devproject.employeeapi.service;

import com.devproject.employeeapi.dto.EmployeeRequestDTO;
import com.devproject.employeeapi.dto.EmployeeResponseDTO;
import com.devproject.employeeapi.exception.DuplicateResourceException;
import com.devproject.employeeapi.exception.ResourceNotFoundException;
import com.devproject.employeeapi.model.Employee;
import com.devproject.employeeapi.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private static final Logger log = LoggerFactory.getLogger(EmployeeServiceImpl.class);

    private final EmployeeRepository employeeRepository;

    @Override
    public EmployeeResponseDTO createEmployee(EmployeeRequestDTO requestDTO) {
        log.info("Attempting to create employee with email: {}", requestDTO.getEmail());

        if (employeeRepository.existsByEmail(requestDTO.getEmail())) {
            log.warn("Employee creation failed - duplicate email: {}", requestDTO.getEmail());
            throw new DuplicateResourceException(
                    "Employee with email '" + requestDTO.getEmail() + "' already exists"
            );
        }

        Employee employee = mapToEntity(requestDTO);
        Employee savedEmployee = employeeRepository.save(employee);

        log.info("Employee created successfully - ID: {}, Name: {} {}, Department: {}",
                savedEmployee.getId(), savedEmployee.getFirstName(),
                savedEmployee.getLastName(), savedEmployee.getDepartment());

        return mapToResponseDTO(savedEmployee);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponseDTO getEmployeeById(Long id) {
        log.debug("Fetching employee with ID: {}", id);

        Employee employee = findEmployeeById(id);

        log.debug("Employee found - ID: {}, Name: {} {}",
                employee.getId(), employee.getFirstName(), employee.getLastName());

        return mapToResponseDTO(employee);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponseDTO> getAllEmployees() {
        log.info("Fetching all employees");

        List<EmployeeResponseDTO> employees = employeeRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());

        log.info("Total employees fetched: {}", employees.size());
        return employees;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponseDTO> getEmployeesByDepartment(String department) {
        log.info("Fetching employees for department: {}", department);

        List<EmployeeResponseDTO> employees = employeeRepository
                .findByDepartmentIgnoreCase(department)
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());

        log.info("Found {} employees in department: {}", employees.size(), department);
        return employees;
    }

    @Override
    public EmployeeResponseDTO updateEmployee(Long id, EmployeeRequestDTO requestDTO) {
        log.info("Attempting to update employee with ID: {}", id);

        Employee existing = findEmployeeById(id);

        if (!existing.getEmail().equalsIgnoreCase(requestDTO.getEmail())
                && employeeRepository.existsByEmail(requestDTO.getEmail())) {
            log.warn("Update failed - email '{}' already in use by another employee", requestDTO.getEmail());
            throw new DuplicateResourceException(
                    "Email '" + requestDTO.getEmail() + "' is already in use by another employee"
            );
        }

        existing.setFirstName(requestDTO.getFirstName());
        existing.setLastName(requestDTO.getLastName());
        existing.setEmail(requestDTO.getEmail());
        existing.setDepartment(requestDTO.getDepartment());
        existing.setPosition(requestDTO.getPosition());
        existing.setSalary(requestDTO.getSalary());

        Employee updated = employeeRepository.save(existing);

        log.info("Employee updated successfully - ID: {}, New Position: {}, New Salary: {}",
                updated.getId(), updated.getPosition(), updated.getSalary());

        return mapToResponseDTO(updated);
    }

    @Override
    public void deleteEmployee(Long id) {
        log.info("Attempting to delete employee with ID: {}", id);

        Employee employee = findEmployeeById(id);
        employeeRepository.delete(employee);

        log.info("Employee deleted successfully - ID: {}, Name: {} {}",
                id, employee.getFirstName(), employee.getLastName());
    }

    private Employee findEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Employee not found with ID: {}", id);
                    return new ResourceNotFoundException("Employee", id);
                });
    }

    private Employee mapToEntity(EmployeeRequestDTO dto) {
        return Employee.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .department(dto.getDepartment())
                .position(dto.getPosition())
                .salary(dto.getSalary())
                .build();
    }

    private EmployeeResponseDTO mapToResponseDTO(Employee employee) {
        return EmployeeResponseDTO.builder()
                .id(employee.getId())
                .firstName(employee.getFirstName())
                .lastName(employee.getLastName())
                .email(employee.getEmail())
                .department(employee.getDepartment())
                .position(employee.getPosition())
                .salary(employee.getSalary())
                .createdAt(employee.getCreatedAt())
                .updatedAt(employee.getUpdatedAt())
                .build();
    }
}
