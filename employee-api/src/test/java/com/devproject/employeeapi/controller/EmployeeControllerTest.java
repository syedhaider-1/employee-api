package com.devproject.employeeapi.controller;

import com.devproject.employeeapi.dto.EmployeeRequestDTO;
import com.devproject.employeeapi.dto.EmployeeResponseDTO;
import com.devproject.employeeapi.exception.DuplicateResourceException;
import com.devproject.employeeapi.exception.ResourceNotFoundException;
import com.devproject.employeeapi.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeController.class)
@DisplayName("Employee Controller Tests")
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService employeeService;

    @Autowired
    private ObjectMapper objectMapper;

    private EmployeeRequestDTO requestDTO;
    private EmployeeResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        requestDTO = EmployeeRequestDTO.builder()
                .firstName("John").lastName("Doe")
                .email("john@test.com").department("Engineering")
                .position("Developer").salary(85000.0).build();

        responseDTO = EmployeeResponseDTO.builder()
                .id(1L).firstName("John").lastName("Doe")
                .email("john@test.com").department("Engineering")
                .position("Developer").salary(85000.0).build();
    }

    @Test
    @DisplayName("POST /api/v1/employees - Returns 201 Created")
    void createEmployee_ShouldReturn201() throws Exception {
        when(employeeService.createEmployee(any())).thenReturn(responseDTO);

        mockMvc.perform(post("/api/v1/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value("john@test.com"))
                .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    @DisplayName("POST /api/v1/employees - Returns 400 when validation fails")
    void createEmployee_WithInvalidData_ShouldReturn400() throws Exception {
        EmployeeRequestDTO invalid = new EmployeeRequestDTO();
        invalid.setEmail("not-an-email");

        mockMvc.perform(post("/api/v1/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("POST /api/v1/employees - Returns 409 when email duplicate")
    void createEmployee_WithDuplicateEmail_ShouldReturn409() throws Exception {
        when(employeeService.createEmployee(any()))
                .thenThrow(new DuplicateResourceException("Email already exists"));

        mockMvc.perform(post("/api/v1/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("GET /api/v1/employees/{id} - Returns 200 with employee")
    void getEmployeeById_ShouldReturn200() throws Exception {
        when(employeeService.getEmployeeById(1L)).thenReturn(responseDTO);

        mockMvc.perform(get("/api/v1/employees/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.firstName").value("John"));
    }

    @Test
    @DisplayName("GET /api/v1/employees/{id} - Returns 404 when not found")
    void getEmployeeById_NotFound_ShouldReturn404() throws Exception {
        when(employeeService.getEmployeeById(99L))
                .thenThrow(new ResourceNotFoundException("Employee", 99L));

        mockMvc.perform(get("/api/v1/employees/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("GET /api/v1/employees - Returns all employees")
    void getAllEmployees_ShouldReturn200() throws Exception {
        when(employeeService.getAllEmployees()).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/v1/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(1));
    }

    @Test
    @DisplayName("PUT /api/v1/employees/{id} - Returns 200 Updated")
    void updateEmployee_ShouldReturn200() throws Exception {
        when(employeeService.updateEmployee(eq(1L), any())).thenReturn(responseDTO);

        mockMvc.perform(put("/api/v1/employees/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("DELETE /api/v1/employees/{id} - Returns 200 Deleted")
    void deleteEmployee_ShouldReturn200() throws Exception {
        doNothing().when(employeeService).deleteEmployee(1L);

        mockMvc.perform(delete("/api/v1/employees/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Employee deleted successfully"));
    }

    @Test
    @DisplayName("DELETE /api/v1/employees/{id} - Returns 404 when not found")
    void deleteEmployee_NotFound_ShouldReturn404() throws Exception {
        doThrow(new ResourceNotFoundException("Employee", 99L))
                .when(employeeService).deleteEmployee(99L);

        mockMvc.perform(delete("/api/v1/employees/99"))
                .andExpect(status().isNotFound());
    }
}
