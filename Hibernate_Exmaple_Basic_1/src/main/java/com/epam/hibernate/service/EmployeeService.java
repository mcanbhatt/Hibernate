package com.epam.hibernate.service;

import com.epam.hibernate.entity.basic.Employee;
import com.epam.hibernate.entity.basic.EmployeeStatus;
import com.epam.hibernate.repository.EmployeeRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Employee Service - Demonstrates:
 * - JPQL queries
 * - Transaction management
 * - EntityManager usage alongside Spring Data JPA
 *
 * Transaction Annotations:
 * @Transactional - Manages transaction boundaries
 *   - propagation: How transactions relate to each other
 *   - isolation: Transaction isolation level
 *   - readOnly: Optimization for read operations
 *   - timeout: Max time for transaction
 *   - rollbackFor: Exceptions that trigger rollback
 */
@Service
@Transactional  // All methods are transactional by default
public class EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Create employee using EntityManager
     */
    public Employee createEmployee(Employee employee) {
        entityManager.persist(employee);
        return employee;
    }

    /**
     * Find employee by ID
     * Read-only transaction for optimization
     */
    @Transactional(readOnly = true)
    public Optional<Employee> findById(Long id) {
        return employeeRepository.findById(id);
    }

    /**
     * Get all employees
     */
    @Transactional(readOnly = true)
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    /**
     * Update employee using merge()
     */
    public Employee updateEmployee(Employee employee) {
        return entityManager.merge(employee);
    }

    /**
     * Delete employee
     */
    public void deleteEmployee(Long id) {
        Employee employee = entityManager.find(Employee.class, id);
        if (employee != null) {
            entityManager.remove(employee);
        }
    }

    // ========================================
    // JPQL QUERY EXAMPLES
    // ========================================

    /**
     * Basic JPQL query
     */
    @Transactional(readOnly = true)
    public List<Employee> findBySalaryGreaterThan(Double salary) {
        String jpql = "SELECT e FROM Employee e WHERE e.salary > :salary";
        TypedQuery<Employee> query = entityManager.createQuery(jpql, Employee.class);
        query.setParameter("salary", salary);
        return query.getResultList();
    }

    /**
     * JPQL with JOIN
     */
    @Transactional(readOnly = true)
    public List<Employee> findByDepartmentName(String departmentName) {
        String jpql = "SELECT e FROM Employee e " +
                      "JOIN e.department d " +
                      "WHERE d.name = :deptName";
        TypedQuery<Employee> query = entityManager.createQuery(jpql, Employee.class);
        query.setParameter("deptName", departmentName);
        return query.getResultList();
    }

    /**
     * JPQL with aggregate functions
     */
    @Transactional(readOnly = true)
    public Double getAverageSalary() {
        String jpql = "SELECT AVG(e.salary) FROM Employee e";
        return entityManager.createQuery(jpql, Double.class).getSingleResult();
    }

    @Transactional(readOnly = true)
    public Long countEmployees() {
        String jpql = "SELECT COUNT(e) FROM Employee e";
        return entityManager.createQuery(jpql, Long.class).getSingleResult();
    }

    @Transactional(readOnly = true)
    public Double getMaxSalary() {
        String jpql = "SELECT MAX(e.salary) FROM Employee e";
        return entityManager.createQuery(jpql, Double.class).getSingleResult();
    }

    /**
     * JPQL with GROUP BY and HAVING
     */
    @Transactional(readOnly = true)
    public List<Object[]> getDepartmentStatistics() {
        String jpql = "SELECT d.name, COUNT(e), AVG(e.salary), MAX(e.salary), MIN(e.salary) " +
                      "FROM Employee e JOIN e.department d " +
                      "GROUP BY d.name " +
                      "HAVING COUNT(e) > 0 " +
                      "ORDER BY AVG(e.salary) DESC";
        return entityManager.createQuery(jpql, Object[].class).getResultList();
    }

    /**
     * JPQL with multiple conditions
     */
    @Transactional(readOnly = true)
    public List<Employee> findByCriteria(Double minSalary, EmployeeStatus status) {
        String jpql = "SELECT e FROM Employee e " +
                      "WHERE e.salary >= :minSalary " +
                      "AND e.status = :status " +
                      "ORDER BY e.salary DESC";
        TypedQuery<Employee> query = entityManager.createQuery(jpql, Employee.class);
        query.setParameter("minSalary", minSalary);
        query.setParameter("status", status);
        return query.getResultList();
    }

    /**
     * JPQL with LIKE
     */
    @Transactional(readOnly = true)
    public List<Employee> findByNamePattern(String pattern) {
        String jpql = "SELECT e FROM Employee e " +
                      "WHERE e.firstName LIKE :pattern " +
                      "OR e.lastName LIKE :pattern";
        TypedQuery<Employee> query = entityManager.createQuery(jpql, Employee.class);
        query.setParameter("pattern", "%" + pattern + "%");
        return query.getResultList();
    }

    /**
     * JPQL with subquery
     */
    @Transactional(readOnly = true)
    public List<Employee> findAboveAverageSalary() {
        String jpql = "SELECT e FROM Employee e " +
                      "WHERE e.salary > (SELECT AVG(e2.salary) FROM Employee e2)";
        return entityManager.createQuery(jpql, Employee.class).getResultList();
    }

    /**
     * Named Query example (defined in Employee entity)
     */
    @Transactional(readOnly = true)
    public List<Employee> findByDepartmentUsingNamedQuery(String deptName) {
        return entityManager.createNamedQuery("Employee.findByDepartment", Employee.class)
                           .setParameter("deptName", deptName)
                           .getResultList();
    }

    /**
     * JPQL with pagination
     */
    @Transactional(readOnly = true)
    public List<Employee> findEmployeesWithPagination(int page, int size) {
        String jpql = "SELECT e FROM Employee e ORDER BY e.id";
        TypedQuery<Employee> query = entityManager.createQuery(jpql, Employee.class);
        query.setFirstResult(page * size);
        query.setMaxResults(size);
        return query.getResultList();
    }

    /**
     * Bulk update using JPQL
     */
    @Transactional
    public int giveRaise(Double percentage) {
        String jpql = "UPDATE Employee e SET e.salary = e.salary * (1 + :percentage / 100)";
        return entityManager.createQuery(jpql)
                           .setParameter("percentage", percentage)
                           .executeUpdate();
    }

    /**
     * Bulk delete using JPQL
     */
    @Transactional
    public int deleteInactiveEmployees() {
        String jpql = "DELETE FROM Employee e WHERE e.status = :status";
        return entityManager.createQuery(jpql)
                           .setParameter("status", EmployeeStatus.INACTIVE)
                           .executeUpdate();
    }

    // ========================================
    // TRANSACTION PROPAGATION EXAMPLES
    // ========================================

    /**
     * REQUIRES_NEW: Always creates new transaction
     * Suspends current transaction if exists
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Employee createEmployeeInNewTransaction(Employee employee) {
        return entityManager.merge(employee);
    }

    /**
     * MANDATORY: Must be called within existing transaction
     * Throws exception if no transaction exists
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public Employee updateEmployeeInExistingTransaction(Employee employee) {
        return entityManager.merge(employee);
    }

    /**
     * NOT_SUPPORTED: Executes non-transactionally
     * Suspends current transaction if exists
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public List<Employee> findAllNonTransactional() {
        return employeeRepository.findAll();
    }

    // ========================================
    // TRANSACTION ISOLATION EXAMPLES
    // ========================================

    /**
     * SERIALIZABLE: Highest isolation level
     * Prevents all concurrency issues but slowest
     */
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public Employee updateSalarySerializable(Long id, Double newSalary) {
        Employee emp = entityManager.find(Employee.class, id);
        emp.setSalary(newSalary);
        return emp;
    }

    /**
     * READ_COMMITTED: Prevents dirty reads
     * Most common isolation level
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Employee findByIdReadCommitted(Long id) {
        return entityManager.find(Employee.class, id);
    }

    /**
     * Transaction with timeout (30 seconds)
     */
    @Transactional(timeout = 30)
    public void longRunningOperation() {
        // Operation must complete within 30 seconds
        System.out.println("Executing long-running operation...");
    }

    /**
     * Rollback for specific exceptions
     */
    @Transactional(rollbackFor = Exception.class)
    public Employee createEmployeeWithRollback(Employee employee) throws Exception {
        entityManager.persist(employee);

        if (employee.getSalary() < 0) {
            throw new Exception("Salary cannot be negative");
        }

        return employee;
    }

    /**
     * No rollback for specific exceptions
     */
    @Transactional(noRollbackFor = IllegalArgumentException.class)
    public Employee createEmployeeNoRollback(Employee employee) {
        entityManager.persist(employee);

        if (employee.getSalary() == null) {
            throw new IllegalArgumentException("Salary is required");
        }

        return employee;
    }
}
