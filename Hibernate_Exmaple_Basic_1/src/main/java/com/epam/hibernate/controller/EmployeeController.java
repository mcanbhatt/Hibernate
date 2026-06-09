package com.epam.hibernate.controller;

import com.epam.hibernate.entity.basic.Employee;
import com.epam.hibernate.entity.basic.EmployeeStatus;
import com.epam.hibernate.service.EmployeeService;
import com.epam.hibernate.service.EntityLifecycleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Employee operations
 *
 * Endpoints demonstrate:
 * - CRUD operations
 * - JPQL queries
 * - Entity lifecycle
 * - Transaction management
 */
@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private EntityLifecycleService lifecycleService;

    /**
     * Get all employees
     * GET /api/employees
     */
    @GetMapping
    public ResponseEntity<List<Employee>> getAllEmployees() {
        List<Employee> employees = employeeService.getAllEmployees();
        return ResponseEntity.ok(employees);
    }

    /**
     * Get employee by ID
     * GET /api/employees/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Employee> getEmployeeById(@PathVariable Long id) {
        return employeeService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Create new employee
     * POST /api/employees
     */
    @PostMapping
    public ResponseEntity<Employee> createEmployee(@RequestBody Employee employee) {
        Employee created = employeeService.createEmployee(employee);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Update employee
     * PUT /api/employees/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Employee> updateEmployee(@PathVariable Long id, @RequestBody Employee employee) {
        employee.setId(id);
        Employee updated = employeeService.updateEmployee(employee);
        return ResponseEntity.ok(updated);
    }

    /**
     * Delete employee
     * DELETE /api/employees/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }

    // ========================================
    // JPQL QUERY ENDPOINTS
    // ========================================

    /**
     * Find employees by salary greater than
     * GET /api/employees/salary/greater-than/{salary}
     */
    @GetMapping("/salary/greater-than/{salary}")
    public ResponseEntity<List<Employee>> findBySalaryGreaterThan(@PathVariable Double salary) {
        List<Employee> employees = employeeService.findBySalaryGreaterThan(salary);
        return ResponseEntity.ok(employees);
    }

    /**
     * Find employees by department name
     * GET /api/employees/department/{name}
     */
    @GetMapping("/department/{name}")
    public ResponseEntity<List<Employee>> findByDepartmentName(@PathVariable String name) {
        List<Employee> employees = employeeService.findByDepartmentName(name);
        return ResponseEntity.ok(employees);
    }

    /**
     * Get average salary
     * GET /api/employees/salary/average
     */
    @GetMapping("/salary/average")
    public ResponseEntity<Double> getAverageSalary() {
        Double avgSalary = employeeService.getAverageSalary();
        return ResponseEntity.ok(avgSalary);
    }

    /**
     * Get max salary
     * GET /api/employees/salary/max
     */
    @GetMapping("/salary/max")
    public ResponseEntity<Double> getMaxSalary() {
        Double maxSalary = employeeService.getMaxSalary();
        return ResponseEntity.ok(maxSalary);
    }

    /**
     * Count employees
     * GET /api/employees/count
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countEmployees() {
        Long count = employeeService.countEmployees();
        return ResponseEntity.ok(count);
    }

    /**
     * Find employees above average salary
     * GET /api/employees/salary/above-average
     */
    @GetMapping("/salary/above-average")
    public ResponseEntity<List<Employee>> findAboveAverageSalary() {
        List<Employee> employees = employeeService.findAboveAverageSalary();
        return ResponseEntity.ok(employees);
    }

    /**
     * Find employees by name pattern
     * GET /api/employees/search?name={pattern}
     */
    @GetMapping("/search")
    public ResponseEntity<List<Employee>> searchByName(@RequestParam String name) {
        List<Employee> employees = employeeService.findByNamePattern(name);
        return ResponseEntity.ok(employees);
    }

    /**
     * Get employees with pagination
     * GET /api/employees/page?page={page}&size={size}
     */
    @GetMapping("/page")
    public ResponseEntity<List<Employee>> getEmployeesWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        List<Employee> employees = employeeService.findEmployeesWithPagination(page, size);
        return ResponseEntity.ok(employees);
    }

    /**
     * Get department statistics
     * GET /api/employees/statistics/department
     */
    @GetMapping("/statistics/department")
    public ResponseEntity<List<Object[]>> getDepartmentStatistics() {
        List<Object[]> stats = employeeService.getDepartmentStatistics();
        return ResponseEntity.ok(stats);
    }

    /**
     * Give raise to all employees
     * PUT /api/employees/raise?percentage={percentage}
     */
    @PutMapping("/raise")
    public ResponseEntity<String> giveRaise(@RequestParam Double percentage) {
        int updated = employeeService.giveRaise(percentage);
        return ResponseEntity.ok("Updated " + updated + " employees");
    }

    // ========================================
    // ENTITY LIFECYCLE DEMONSTRATIONS
    // ========================================

    /**
     * Demonstrate complete entity lifecycle
     * GET /api/employees/demo/lifecycle
     */
    @GetMapping("/demo/lifecycle")
    public ResponseEntity<String> demonstrateLifecycle() {
        lifecycleService.demonstrateLifecycle();
        return ResponseEntity.ok("Entity lifecycle demonstration completed. Check console logs.");
    }

    /**
     * Demonstrate persist operation
     * GET /api/employees/demo/persist
     */
    @GetMapping("/demo/persist")
    public ResponseEntity<Employee> demonstratePersist() {
        Employee employee = lifecycleService.demonstratePersist();
        return ResponseEntity.ok(employee);
    }

    /**
     * Demonstrate find operation
     * GET /api/employees/demo/find/{id}
     */
    @GetMapping("/demo/find/{id}")
    public ResponseEntity<Employee> demonstrateFind(@PathVariable Long id) {
        Employee employee = lifecycleService.demonstrateFind(id);
        return ResponseEntity.ok(employee);
    }

    /**
     * Demonstrate flush operation
     * GET /api/employees/demo/flush
     */
    @GetMapping("/demo/flush")
    public ResponseEntity<String> demonstrateFlush() {
        lifecycleService.demonstrateFlush();
        return ResponseEntity.ok("Flush demonstration completed. Check console logs.");
    }

    /**
     * Demonstrate cascading operations
     * GET /api/employees/demo/cascade
     */
    @GetMapping("/demo/cascade")
    public ResponseEntity<String> demonstrateCascading() {
        lifecycleService.demonstrateCascading();
        return ResponseEntity.ok("Cascading demonstration completed. Check console logs.");
    }
}
