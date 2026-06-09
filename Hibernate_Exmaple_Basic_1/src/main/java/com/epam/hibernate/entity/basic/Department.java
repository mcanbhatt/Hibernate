package com.epam.hibernate.entity.basic;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

/**
 * Department Entity - Demonstrates One-to-Many relationship and Cascading
 *
 * Cascade Types demonstrated:
 * - CascadeType.PERSIST: When department is persisted, employees are also persisted
 * - CascadeType.MERGE: When department is merged, employees are also merged
 * - CascadeType.REMOVE: When department is removed, employees are also removed (if orphanRemoval=true)
 * - CascadeType.ALL: All cascade operations
 *
 * OrphanRemoval: If an employee is removed from the department's list, it's deleted from DB
 */
@Entity
@Table(name = "departments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(length = 255)
    private String description;

    @Column(length = 100)
    private String location;

    /**
     * One-to-Many relationship with Employee
     *
     * mappedBy: Indicates this is the inverse side of the relationship
     * cascade: Operations on Department will cascade to Employees
     * orphanRemoval: If employee is removed from list, it's deleted from DB
     * fetch: LAZY means employees are loaded only when accessed
     */
    @OneToMany(
        mappedBy = "department",
        cascade = CascadeType.ALL,
        orphanRemoval = true,
        fetch = FetchType.LAZY
    )
    @ToString.Exclude
    private List<Employee> employees = new ArrayList<>();

    // Constructor without ID
    public Department(String name, String description, String location) {
        this.name = name;
        this.description = description;
        this.location = location;
    }

    /**
     * Helper method to add employee and maintain bidirectional relationship
     * This ensures both sides of the relationship are properly set
     */
    public void addEmployee(Employee employee) {
        employees.add(employee);
        employee.setDepartment(this);
    }

    /**
     * Helper method to remove employee and maintain bidirectional relationship
     * With orphanRemoval=true, the employee will be deleted from DB
     */
    public void removeEmployee(Employee employee) {
        employees.remove(employee);
        employee.setDepartment(null);
    }
}
