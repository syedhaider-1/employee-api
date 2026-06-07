package com.devproject.employeeapi.controller;

import com.devproject.employeeapi.dto.ApiResponse;
import com.devproject.employeeapi.dto.EmployeeRequestDTO;
import com.devproject.employeeapi.dto.EmployeeResponseDTO;
import com.devproject.employeeapi.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private static final Logger log = LoggerFactory.getLogger(EmployeeController.class);

    private final EmployeeService employeeService;

    @PostMapping
    public ResponseEntity<ApiResponse<EmployeeResponseDTO>> createEmployee(
            @Valid @RequestBody EmployeeRequestDTO requestDTO) {
        log.info("POST /api/v1/employees - Creating employee: {}", requestDTO.getEmail());
        EmployeeResponseDTO created = employeeService.createEmployee(requestDTO);
        log.info("POST /api/v1/employees - Response: 201 Created, ID: {}", created.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Employee created successfully", created));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponseDTO>> getEmployeeById(@PathVariable Long id) {
        log.info("GET /api/v1/employees/{} - Fetching employee", id);
        EmployeeResponseDTO employee = employeeService.getEmployeeById(id);
        return ResponseEntity.ok(ApiResponse.success("Employee retrieved successfully", employee));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<EmployeeResponseDTO>>> getAllEmployees(
            @RequestParam(required = false) String department) {
        log.info("GET /api/v1/employees - department filter: {}", department);
        List<EmployeeResponseDTO> employees = (department != null && !department.isBlank())
                ? employeeService.getEmployeesByDepartment(department)
                : employeeService.getAllEmployees();
        log.info("GET /api/v1/employees - Returning {} employees", employees.size());
        return ResponseEntity.ok(ApiResponse.success(
                "Employees retrieved successfully (" + employees.size() + " found)", employees));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponseDTO>> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeRequestDTO requestDTO) {
        log.info("PUT /api/v1/employees/{} - Updating employee", id);
        EmployeeResponseDTO updated = employeeService.updateEmployee(id, requestDTO);
        return ResponseEntity.ok(ApiResponse.success("Employee updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteEmployee(@PathVariable Long id) {
        log.info("DELETE /api/v1/employees/{} - Deleting employee", id);
        employeeService.deleteEmployee(id);
        log.info("DELETE /api/v1/employees/{} - Employee deleted successfully", id);
        return ResponseEntity.ok(ApiResponse.success("Employee deleted successfully", null));
    }
}
