package com.devproject.employeeapi;

import com.devproject.employeeapi.model.Employee;
import com.devproject.employeeapi.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Seeds demo data on startup so the API is immediately testable.
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final EmployeeRepository employeeRepository;

    @Override
    public void run(String... args) {
        if (employeeRepository.count() == 0) {
            List<Employee> employees = List.of(
                Employee.builder()
                    .firstName("Alice").lastName("Johnson")
                    .email("alice.johnson@company.com")
                    .department("Engineering").position("Senior Developer")
                    .salary(95000.0).build(),

                Employee.builder()
                    .firstName("Bob").lastName("Williams")
                    .email("bob.williams@company.com")
                    .department("Engineering").position("DevOps Engineer")
                    .salary(88000.0).build(),

                Employee.builder()
                    .firstName("Carol").lastName("Martinez")
                    .email("carol.martinez@company.com")
                    .department("Product").position("Product Manager")
                    .salary(105000.0).build(),

                Employee.builder()
                    .firstName("David").lastName("Lee")
                    .email("david.lee@company.com")
                    .department("Design").position("UI/UX Designer")
                    .salary(82000.0).build()
            );
            employeeRepository.saveAll(employees);
            System.out.println(">>> Seeded " + employees.size() + " demo employees.");
        }
    }
}
