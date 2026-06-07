package com.devproject.employeeapi;

import com.devproject.employeeapi.dto.EmployeeRequestDTO;
import com.devproject.employeeapi.dto.EmployeeResponseDTO;
import com.devproject.employeeapi.exception.DuplicateResourceException;
import com.devproject.employeeapi.exception.ResourceNotFoundException;
import com.devproject.employeeapi.model.Employee;
import com.devproject.employeeapi.repository.EmployeeRepository;
import com.devproject.employeeapi.service.EmployeeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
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

    @Test
    void createEmployee_ShouldReturnCreatedEmployee() {
        when(employeeRepository.existsByEmail(requestDTO.getEmail())).thenReturn(false);
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);

        EmployeeResponseDTO result = employeeService.createEmployee(requestDTO);

        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo("alice@test.com");
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    @Test
    void createEmployee_WithDuplicateEmail_ShouldThrowException() {
        when(employeeRepository.existsByEmail(requestDTO.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> employeeService.createEmployee(requestDTO))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("alice@test.com");

        verify(employeeRepository, never()).save(any());
    }

    @Test
    void getEmployeeById_ShouldReturnEmployee() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        EmployeeResponseDTO result = employeeService.getEmployeeById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getFirstName()).isEqualTo("Alice");
    }

    @Test
    void getEmployeeById_WithInvalidId_ShouldThrowException() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.getEmployeeById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void getAllEmployees_ShouldReturnList() {
        when(employeeRepository.findAll()).thenReturn(List.of(employee));

        List<EmployeeResponseDTO> result = employeeService.getAllEmployees();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getDepartment()).isEqualTo("Engineering");
    }

    @Test
    void deleteEmployee_ShouldDeleteSuccessfully() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        employeeService.deleteEmployee(1L);

        verify(employeeRepository, times(1)).delete(employee);
    }
}
