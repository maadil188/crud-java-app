package com.crud.repository;

import com.crud.entity.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    private Employee employee;

    @BeforeEach
    void setUp() {
        employee = Employee.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john@example.com")
                .department("IT")
                .salary(50000.0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testSaveEmployee() {
        Employee savedEmployee = employeeRepository.save(employee);

        assertNotNull(savedEmployee);
        assertNotNull(savedEmployee.getId());
        assertEquals("John", savedEmployee.getFirstName());
    }

    @Test
    void testFindById() {
        Employee savedEmployee = employeeRepository.save(employee);

        Optional<Employee> foundEmployee = employeeRepository.findById(savedEmployee.getId());

        assertTrue(foundEmployee.isPresent());
        assertEquals("John", foundEmployee.get().getFirstName());
    }

    @Test
    void testFindByEmail() {
        employeeRepository.save(employee);

        Optional<Employee> foundEmployee = employeeRepository.findByEmail("john@example.com");

        assertTrue(foundEmployee.isPresent());
        assertEquals("John", foundEmployee.get().getFirstName());
    }

    @Test
    void testFindByDepartment() {
        employeeRepository.save(employee);

        List<Employee> employees = employeeRepository.findByDepartment("IT");

        assertNotNull(employees);
        assertEquals(1, employees.size());
        assertEquals("IT", employees.get(0).getDepartment());
    }

    @Test
    void testFindByFirstNameContainingIgnoreCase() {
        employeeRepository.save(employee);

        List<Employee> employees = employeeRepository.findByFirstNameContainingIgnoreCase("john");

        assertNotNull(employees);
        assertEquals(1, employees.size());
        assertEquals("John", employees.get(0).getFirstName());
    }

    @Test
    void testUpdateEmployee() {
        Employee savedEmployee = employeeRepository.save(employee);
        savedEmployee.setEmail("newemail@example.com");

        Employee updatedEmployee = employeeRepository.save(savedEmployee);

        assertEquals("newemail@example.com", updatedEmployee.getEmail());
    }

    @Test
    void testDeleteEmployee() {
        Employee savedEmployee = employeeRepository.save(employee);

        employeeRepository.deleteById(savedEmployee.getId());

        Optional<Employee> deletedEmployee = employeeRepository.findById(savedEmployee.getId());

        assertTrue(deletedEmployee.isEmpty());
    }

    @Test
    void testFindAll() {
        Employee employee2 = Employee.builder()
                .firstName("Jane")
                .lastName("Smith")
                .email("jane@example.com")
                .department("HR")
                .salary(45000.0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        employeeRepository.save(employee);
        employeeRepository.save(employee2);

        List<Employee> employees = employeeRepository.findAll();

        assertNotNull(employees);
        assertEquals(2, employees.size());
    }
}
