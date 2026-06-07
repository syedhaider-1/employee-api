package com.devproject.employeeapi;

import com.devproject.employeeapi.dto.EmployeeRequestDTO;
import com.devproject.employeeapi.dto.EmployeeResponseDTO;
import com.devproject.employeeapi.exception.DuplicateResourceException;
import com.devproject.employeeapi.exception.ResourceNotFoundException;
import com.devproject.employeeapi.model.Employee;
import com.devproject.employeeapi.repository.EmployeeRepository;
import com.devproject.employeeapi.service.EmployeeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Employee Service Unit Tests")
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Employee employee;
    private EmployeeRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        employee = Employee.builder()
                .id(1L)
                .firstName("Alice")
                .lastName("Johnson")
                .email("alice@test.com")
                .department("Engineering")
                .position("Developer")
                .salary(90000.0)
                .build();

        requestDTO = EmployeeRequestDTO.builder()
                .firstName("Alice")
                .lastName("Johnson")
                .email("alice@test.com")
                .department("Engineering")
                .position("Developer")
                .salary(90000.0)
                .build();
    }

    // ─── CREATE TESTS ───────────────────────────────────────────

    @Test
    @DisplayName("Create Employee - Success")
    void createEmployee_ShouldReturnCreatedEmployee() {
        when(employeeRepository.existsByEmail(requestDTO.getEmail())).thenReturn(false);
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);

        EmployeeResponseDTO result = employeeService.createEmployee(requestDTO);

        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo("alice@test.com");
        assertThat(result.getFirstName()).isEqualTo("Alice");
        assertThat(result.getDepartment()).isEqualTo("Engineering");
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    @Test
    @DisplayName("Create Employee - Duplicate Email throws DuplicateResourceException")
    void createEmployee_WithDuplicateEmail_ShouldThrowException() {
        when(employeeRepository.existsByEmail(requestDTO.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> employeeService.createEmployee(requestDTO))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("alice@test.com");

        verify(employeeRepository, never()).save(any());
    }

    @Test
    @DisplayName("Create Employee - Salary is stored correctly")
    void createEmployee_ShouldStoreSalaryCorrectly() {
        when(employeeRepository.existsByEmail(any())).thenReturn(false);
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);

        EmployeeResponseDTO result = employeeService.createEmployee(requestDTO);

        assertThat(result.getSalary()).isEqualTo(90000.0);
    }

    // ─── GET BY ID TESTS ─────────────────────────────────────────

    @Test
    @DisplayName("Get Employee By ID - Success")
    void getEmployeeById_ShouldReturnEmployee() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        EmployeeResponseDTO result = employeeService.getEmployeeById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getFirstName()).isEqualTo("Alice");
        assertThat(result.getEmail()).isEqualTo("alice@test.com");
    }

    @Test
    @DisplayName("Get Employee By ID - Not Found throws ResourceNotFoundException")
    void getEmployeeById_WithInvalidId_ShouldThrowException() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.getEmployeeById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ─── GET ALL TESTS ───────────────────────────────────────────

    @Test
    @DisplayName("Get All Employees - Returns full list")
    void getAllEmployees_ShouldReturnList() {
        Employee employee2 = Employee.builder()
                .id(2L).firstName("Bob").lastName("Smith")
                .email("bob@test.com").department("Design")
                .position("Designer").salary(75000.0).build();

        when(employeeRepository.findAll()).thenReturn(Arrays.asList(employee, employee2));

        List<EmployeeResponseDTO> result = employeeService.getAllEmployees();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getDepartment()).isEqualTo("Engineering");
        assertThat(result.get(1).getDepartment()).isEqualTo("Design");
    }

    @Test
    @DisplayName("Get All Employees - Empty list when no employees")
    void getAllEmployees_WhenEmpty_ShouldReturnEmptyList() {
        when(employeeRepository.findAll()).thenReturn(Collections.emptyList());

        List<EmployeeResponseDTO> result = employeeService.getAllEmployees();

        assertThat(result).isEmpty();
    }

    // ─── GET BY DEPARTMENT TESTS ─────────────────────────────────

    @Test
    @DisplayName("Get Employees By Department - Returns filtered list")
    void getEmployeesByDepartment_ShouldReturnFilteredList() {
        when(employeeRepository.findByDepartmentIgnoreCase("Engineering"))
                .thenReturn(List.of(employee));

        List<EmployeeResponseDTO> result = employeeService.getEmployeesByDepartment("Engineering");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getDepartment()).isEqualTo("Engineering");
    }

    @Test
    @DisplayName("Get Employees By Department - Returns empty when department not found")
    void getEmployeesByDepartment_WhenNotFound_ShouldReturnEmpty() {
        when(employeeRepository.findByDepartmentIgnoreCase("HR"))
                .thenReturn(Collections.emptyList());

        List<EmployeeResponseDTO> result = employeeService.getEmployeesByDepartment("HR");

        assertThat(result).isEmpty();
    }

    // ─── UPDATE TESTS ─────────────────────────────────────────────

    @Test
    @DisplayName("Update Employee - Success")
    void updateEmployee_ShouldReturnUpdatedEmployee() {
        Employee updated = Employee.builder()
                .id(1L).firstName("Alice").lastName("Johnson")
                .email("alice@test.com").department("Engineering")
                .position("Senior Developer").salary(110000.0).build();

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(any(Employee.class))).thenReturn(updated);

        EmployeeResponseDTO result = employeeService.updateEmployee(1L, requestDTO);

        assertThat(result).isNotNull();
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    @Test
    @DisplayName("Update Employee - Not Found throws ResourceNotFoundException")
    void updateEmployee_WithInvalidId_ShouldThrowException() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.updateEmployee(99L, requestDTO))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Update Employee - Duplicate Email throws DuplicateResourceException")
    void updateEmployee_WithDuplicateEmail_ShouldThrowException() {
        requestDTO.setEmail("other@test.com");

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(employeeRepository.existsByEmail("other@test.com")).thenReturn(true);

        assertThatThrownBy(() -> employeeService.updateEmployee(1L, requestDTO))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("other@test.com");
    }

    // ─── DELETE TESTS ─────────────────────────────────────────────

    @Test
    @DisplayName("Delete Employee - Success")
    void deleteEmployee_ShouldDeleteSuccessfully() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        employeeService.deleteEmployee(1L);

        verify(employeeRepository, times(1)).delete(employee);
    }

    @Test
    @DisplayName("Delete Employee - Not Found throws ResourceNotFoundException")
    void deleteEmployee_WithInvalidId_ShouldThrowException() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.deleteEmployee(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");

        verify(employeeRepository, never()).delete(any());
    }
}
