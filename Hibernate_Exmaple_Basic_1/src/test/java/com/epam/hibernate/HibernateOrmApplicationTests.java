package com.epam.hibernate;

import com.epam.hibernate.entity.basic.Employee;
import com.epam.hibernate.entity.basic.EmployeeStatus;
import com.epam.hibernate.repository.EmployeeRepository;
import com.epam.hibernate.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for Hibernate ORM application
 */
@SpringBootTest
class HibernateOrmApplicationTests {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Test
    void contextLoads() {
        assertNotNull(employeeService);
        assertNotNull(employeeRepository);
    }

    @Test
    void testCreateEmployee() {
        Employee emp = new Employee();
        emp.setFirstName("Test");
        emp.setLastName("Employee");
        emp.setEmail("test" + System.currentTimeMillis() + "@test.com");
        emp.setSalary(60000.0);
        emp.setHireDate(LocalDate.now());
        emp.setStatus(EmployeeStatus.ACTIVE);

        Employee created = employeeService.createEmployee(emp);

        assertNotNull(created.getId());
        assertEquals("Test", created.getFirstName());
    }

    @Test
    void testFindAllEmployees() {
        List<Employee> employees = employeeService.getAllEmployees();
        assertNotNull(employees);
        assertTrue(employees.size() > 0);
    }

    @Test
    void testFindBySalaryGreaterThan() {
        List<Employee> employees = employeeService.findBySalaryGreaterThan(70000.0);
        assertNotNull(employees);

        for (Employee emp : employees) {
            assertTrue(emp.getSalary() > 70000.0);
        }
    }

    @Test
    void testGetAverageSalary() {
        Double avgSalary = employeeService.getAverageSalary();
        assertNotNull(avgSalary);
        assertTrue(avgSalary > 0);
    }

    @Test
    void testCountEmployees() {
        Long count = employeeService.countEmployees();
        assertNotNull(count);
        assertTrue(count > 0);
    }

    @Test
    void testSpringDataJpaRepository() {
        // Test derived query methods
        List<Employee> employees = employeeRepository.findByStatus(EmployeeStatus.ACTIVE);
        assertNotNull(employees);

        for (Employee emp : employees) {
            assertEquals(EmployeeStatus.ACTIVE, emp.getStatus());
        }
    }

    @Test
    void testNamedQuery() {
        List<Employee> employees = employeeService.findByDepartmentUsingNamedQuery("IT");
        assertNotNull(employees);
    }
}
