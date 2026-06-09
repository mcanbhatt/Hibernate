package com.epam.hibernate.repository;

import com.epam.hibernate.entity.basic.Employee;
import com.epam.hibernate.entity.basic.EmployeeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Employee Repository using Spring Data JPA
 *
 * Spring Data JPA provides:
 * - CRUD operations out-of-the-box
 * - Query methods from method names
 * - @Query for custom JPQL/native queries
 * - Pagination and sorting support
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    // Query methods derived from method names
    List<Employee> findByFirstName(String firstName);

    List<Employee> findByLastName(String lastName);

    List<Employee> findByEmail(String email);

    List<Employee> findBySalaryGreaterThan(Double salary);

    List<Employee> findBySalaryBetween(Double minSalary, Double maxSalary);

    List<Employee> findByStatus(EmployeeStatus status);

    List<Employee> findByDepartmentName(String departmentName);

    // Custom JPQL queries using @Query
    @Query("SELECT e FROM Employee e WHERE e.salary > :salary ORDER BY e.salary DESC")
    List<Employee> findHighEarners(@Param("salary") Double salary);

    @Query("SELECT e FROM Employee e JOIN FETCH e.department WHERE e.id = :id")
    Employee findByIdWithDepartment(@Param("id") Long id);

    @Query("SELECT e FROM Employee e JOIN FETCH e.address WHERE e.id = :id")
    Employee findByIdWithAddress(@Param("id") Long id);

    // Named query (defined in Employee entity)
    @Query(name = "Employee.findByDepartment")
    List<Employee> findByDepartmentUsingNamedQuery(@Param("deptName") String deptName);

    // Aggregate query
    @Query("SELECT AVG(e.salary) FROM Employee e")
    Double findAverageSalary();

    @Query("SELECT MAX(e.salary) FROM Employee e")
    Double findMaxSalary();

    @Query("SELECT COUNT(e) FROM Employee e WHERE e.department.name = :deptName")
    Long countByDepartmentName(@Param("deptName") String deptName);

    // Native SQL query
    @Query(value = "SELECT * FROM employees WHERE salary > :salary", nativeQuery = true)
    List<Employee> findHighEarnersNative(@Param("salary") Double salary);
}
