package com.epam.hibernate.entity.basic;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;

/**
 * Employee Entity - Demonstrates basic JPA annotations
 *
 * Annotations covered:
 * - @Entity: Marks class as JPA entity
 * - @Table: Specifies table name and schema
 * - @Id: Primary key
 * - @GeneratedValue: Auto-generation strategy
 * - @Column: Column mapping with properties
 * - @ManyToOne: Many-to-one relationship
 * - @OneToOne: One-to-one relationship
 * - @Temporal: Date/time mapping
 * - @Enumerated: Enum mapping
 * - @Transient: Non-persistent field
 */
@Entity
@Table(name = "employees", schema = "public")
@Data
@NoArgsConstructor
@AllArgsConstructor
@NamedQueries({
    @NamedQuery(
        name = "Employee.findByDepartment",
        query = "SELECT e FROM Employee e WHERE e.department.name = :deptName"
    ),
    @NamedQuery(
        name = "Employee.findHighEarners",
        query = "SELECT e FROM Employee e WHERE e.salary > :minSalary ORDER BY e.salary DESC"
    )
})
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    @Column(unique = true, nullable = false, length = 100)
    private String email;

    @Column(name = "salary", nullable = false)
    private Double salary;

    @Column(name = "hire_date")
    private LocalDate hireDate;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private EmployeeStatus status = EmployeeStatus.ACTIVE;

    // Many-to-One relationship with Department
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    @ToString.Exclude
    private Department department;

    // One-to-One relationship with Address
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "address_id", referencedColumnName = "id")
    @ToString.Exclude
    private Address address;

    // Transient field (not persisted)
    @Transient
    private Integer yearsOfService;

    // Helper method to calculate years of service
    public Integer getYearsOfService() {
        if (hireDate != null) {
            return LocalDate.now().getYear() - hireDate.getYear();
        }
        return 0;
    }

    // Helper method to set bidirectional relationship
    public void setDepartment(Department department) {
        this.department = department;
    }

    // Lifecycle callbacks
    @PrePersist
    protected void onCreate() {
        System.out.println("@PrePersist: Employee " + firstName + " is about to be persisted");
        if (hireDate == null) {
            hireDate = LocalDate.now();
        }
    }

    @PostPersist
    protected void onPersist() {
        System.out.println("@PostPersist: Employee " + firstName + " has been persisted with ID: " + id);
    }

    @PreUpdate
    protected void onUpdate() {
        System.out.println("@PreUpdate: Employee " + firstName + " is about to be updated");
    }

    @PostUpdate
    protected void onUpdated() {
        System.out.println("@PostUpdate: Employee " + firstName + " has been updated");
    }

    @PreRemove
    protected void onRemove() {
        System.out.println("@PreRemove: Employee " + firstName + " is about to be removed");
    }

    @PostRemove
    protected void onRemoved() {
        System.out.println("@PostRemove: Employee " + firstName + " has been removed");
    }
}
