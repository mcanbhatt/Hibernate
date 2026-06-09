package com.epam.hibernate.repository;

import com.epam.hibernate.entity.basic.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Department Repository using Spring Data JPA
 */
@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    // Query methods
    Optional<Department> findByName(String name);

    List<Department> findByLocation(String location);

    // JPQL with JOIN FETCH to avoid N+1 problem
    @Query("SELECT d FROM Department d JOIN FETCH d.employees WHERE d.id = :id")
    Department findByIdWithEmployees(@Param("id") Long id);

    // Fetch all departments with their employees (eager loading)
    @Query("SELECT DISTINCT d FROM Department d LEFT JOIN FETCH d.employees")
    List<Department> findAllWithEmployees();

    // Count employees in department
    @Query("SELECT COUNT(e) FROM Department d JOIN d.employees e WHERE d.id = :id")
    Long countEmployeesInDepartment(@Param("id") Long id);
}
