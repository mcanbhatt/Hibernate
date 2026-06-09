package com.epam.hibernate.service;

import com.epam.hibernate.entity.basic.Department;
import com.epam.hibernate.entity.basic.Employee;
import com.epam.hibernate.repository.DepartmentRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Department Service - Demonstrates:
 * - Cascading operations (CascadeType.ALL)
 * - Orphan removal
 * - Bidirectional relationships
 * - N+1 problem avoidance with JOIN FETCH
 */
@Service
@Transactional
public class DepartmentService {

    @Autowired
    private DepartmentRepository departmentRepository;

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Create department
     */
    public Department createDepartment(Department department) {
        return departmentRepository.save(department);
    }

    /**
     * Find department by ID
     */
    @Transactional(readOnly = true)
    public Optional<Department> findById(Long id) {
        return departmentRepository.findById(id);
    }

    /**
     * Get all departments
     */
    @Transactional(readOnly = true)
    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    /**
     * Update department
     */
    public Department updateDepartment(Department department) {
        return departmentRepository.save(department);
    }

    /**
     * Delete department
     * Demonstrates CASCADE.ALL - all employees will also be deleted
     */
    public void deleteDepartment(Long id) {
        System.out.println("\n=== CASCADING DELETE ===");
        Department dept = entityManager.find(Department.class, id);
        if (dept != null) {
            System.out.println("Deleting department: " + dept.getName());
            System.out.println("Number of employees: " + dept.getEmployees().size());
            entityManager.remove(dept);
            System.out.println("CASCADE.ALL will delete all employees!");
        }
    }

    // ========================================
    // CASCADING OPERATION DEMONSTRATIONS
    // ========================================

    /**
     * Demonstrates CASCADE.PERSIST
     * When department is persisted, all employees are also persisted
     */
    public Department demonstrateCascadePersist(Department department, List<Employee> employees) {
        System.out.println("\n=== CASCADE.PERSIST ===");

        // Add employees to department
        for (Employee emp : employees) {
            department.addEmployee(emp);
        }

        System.out.println("Persisting department with " + employees.size() + " employees");
        entityManager.persist(department);
        entityManager.flush();

        System.out.println("Department ID: " + department.getId());
        System.out.println("All employees persisted automatically due to CASCADE.PERSIST!");

        return department;
    }

    /**
     * Demonstrates CASCADE.MERGE
     * When department is merged, all employees are also merged
     */
    public Department demonstrateCascadeMerge(Department detachedDepartment) {
        System.out.println("\n=== CASCADE.MERGE ===");

        System.out.println("Merging detached department");
        Department managedDept = entityManager.merge(detachedDepartment);

        System.out.println("Department and all employees merged!");
        return managedDept;
    }

    /**
     * Demonstrates ORPHAN REMOVAL
     * When employee is removed from department's list, it's deleted from DB
     */
    public void demonstrateOrphanRemoval(Long departmentId, int employeeIndex) {
        System.out.println("\n=== ORPHAN REMOVAL ===");

        Department dept = entityManager.find(Department.class, departmentId);
        if (dept != null && !dept.getEmployees().isEmpty()) {
            Employee removedEmp = dept.getEmployees().get(employeeIndex);
            System.out.println("Removing employee from department: " + removedEmp.getFirstName());

            dept.removeEmployee(removedEmp);
            entityManager.flush();

            System.out.println("Employee deleted from database due to orphanRemoval=true!");
        }
    }

    /**
     * Demonstrates proper bidirectional relationship management
     */
    public Department addEmployeeToDepartment(Long departmentId, Employee employee) {
        Department dept = entityManager.find(Department.class, departmentId);
        if (dept != null) {
            // Using helper method to maintain bidirectional relationship
            dept.addEmployee(employee);
            entityManager.persist(employee);
        }
        return dept;
    }

    /**
     * Find department with employees (avoids N+1 problem)
     * Uses JOIN FETCH for eager loading
     */
    @Transactional(readOnly = true)
    public Department findDepartmentWithEmployees(Long id) {
        System.out.println("\n=== AVOIDING N+1 PROBLEM ===");

        String jpql = "SELECT d FROM Department d " +
                      "LEFT JOIN FETCH d.employees " +
                      "WHERE d.id = :id";

        Department dept = entityManager.createQuery(jpql, Department.class)
                                      .setParameter("id", id)
                                      .getSingleResult();

        System.out.println("Department: " + dept.getName());
        System.out.println("Employees loaded: " + dept.getEmployees().size());
        System.out.println("All data fetched in SINGLE query!");

        return dept;
    }

    /**
     * Demonstrates N+1 problem (BAD PRACTICE)
     */
    @Transactional(readOnly = true)
    public void demonstrateN1Problem() {
        System.out.println("\n=== N+1 PROBLEM (BAD) ===");

        // 1 query to get all departments
        List<Department> departments = departmentRepository.findAll();
        System.out.println("Query 1: Fetched " + departments.size() + " departments");

        // N queries (one per department) to get employees
        for (Department dept : departments) {
            int empCount = dept.getEmployees().size(); // Triggers lazy loading
            System.out.println("Query N: Fetched " + empCount + " employees for " + dept.getName());
        }

        System.out.println("Total queries: 1 + " + departments.size() + " = " + (1 + departments.size()));
        System.out.println("This is inefficient! Use JOIN FETCH instead.");
    }

    /**
     * Get department statistics using JPQL
     */
    @Transactional(readOnly = true)
    public List<Object[]> getDepartmentEmployeeCount() {
        String jpql = "SELECT d.name, COUNT(e) " +
                      "FROM Department d LEFT JOIN d.employees e " +
                      "GROUP BY d.name " +
                      "ORDER BY COUNT(e) DESC";

        return entityManager.createQuery(jpql, Object[].class).getResultList();
    }
}
