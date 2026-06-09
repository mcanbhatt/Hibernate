package com.epam.hibernate.config;

import com.epam.hibernate.entity.basic.Department;
import com.epam.hibernate.entity.basic.Employee;
import com.epam.hibernate.entity.basic.EmployeeStatus;
import com.epam.hibernate.repository.DepartmentRepository;
import com.epam.hibernate.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Data Loader (Optional Alternative to data.sql)
 *
 * This component demonstrates programmatic data loading.
 * It runs after application startup and initializes the database with sample data.
 *
 * CURRENT SETUP: We're using data.sql for loading sample data.
 * This class is commented out to avoid duplicate data.
 *
 * To use this instead of data.sql:
 * 1. Uncomment the @Component annotation below
 * 2. Remove or comment out data.sql
 * 3. Remove spring.jpa.defer-datasource-initialization from application.properties
 *
 * PROS of Programmatic Loading:
 * - Type-safe (compile-time checking)
 * - Can use repository/service layer logic
 * - Better for complex data setup
 * - Easier to debug
 * - Can conditionally load data
 *
 * CONS:
 * - More verbose than SQL
 * - Slower than bulk SQL inserts
 * - Mixed concerns (data with code)
 */
// @Component  // Uncomment to enable programmatic data loading
public class DataLoader implements CommandLineRunner {

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("\n========================================");
        System.out.println("DataLoader: Checking if sample data exists...");
        System.out.println("========================================\n");

        // Only load data if database is empty
        if (departmentRepository.count() == 0) {
            System.out.println("DataLoader: Database is empty. Loading sample data...");
            loadSampleData();
            System.out.println("DataLoader: Sample data loaded successfully!\n");
        } else {
            System.out.println("DataLoader: Sample data already exists. Skipping...\n");
        }
    }

    private void loadSampleData() {
        // Create Departments
        Department itDept = new Department();
        itDept.setName("IT");
        itDept.setDescription("Information Technology Department");
        itDept.setLocation("New York");
        departmentRepository.save(itDept);

        Department hrDept = new Department();
        hrDept.setName("HR");
        hrDept.setDescription("Human Resources Department");
        hrDept.setLocation("Chicago");
        departmentRepository.save(hrDept);

        Department financeDept = new Department();
        financeDept.setName("Finance");
        financeDept.setDescription("Finance and Accounting Department");
        financeDept.setLocation("Boston");
        departmentRepository.save(financeDept);

        Department marketingDept = new Department();
        marketingDept.setName("Marketing");
        marketingDept.setDescription("Marketing and Sales Department");
        marketingDept.setLocation("San Francisco");
        departmentRepository.save(marketingDept);

        System.out.println("  ✓ Created 4 departments");

        // Create Employees
        Employee emp1 = new Employee();
        emp1.setFirstName("John");
        emp1.setLastName("Doe");
        emp1.setEmail("john.doe@company.com");
        emp1.setSalary(75000.0);
        emp1.setHireDate(LocalDate.of(2020, 1, 15));
        emp1.setStatus(EmployeeStatus.ACTIVE);
        emp1.setDepartment(itDept);
        employeeRepository.save(emp1);

        Employee emp2 = new Employee();
        emp2.setFirstName("Jane");
        emp2.setLastName("Smith");
        emp2.setEmail("jane.smith@company.com");
        emp2.setSalary(82000.0);
        emp2.setHireDate(LocalDate.of(2019, 3, 20));
        emp2.setStatus(EmployeeStatus.ACTIVE);
        emp2.setDepartment(itDept);
        employeeRepository.save(emp2);

        Employee emp3 = new Employee();
        emp3.setFirstName("Bob");
        emp3.setLastName("Johnson");
        emp3.setEmail("bob.johnson@company.com");
        emp3.setSalary(65000.0);
        emp3.setHireDate(LocalDate.of(2021, 6, 10));
        emp3.setStatus(EmployeeStatus.ACTIVE);
        emp3.setDepartment(hrDept);
        employeeRepository.save(emp3);

        Employee emp4 = new Employee();
        emp4.setFirstName("Alice");
        emp4.setLastName("Williams");
        emp4.setEmail("alice.williams@company.com");
        emp4.setSalary(78000.0);
        emp4.setHireDate(LocalDate.of(2020, 9, 5));
        emp4.setStatus(EmployeeStatus.ACTIVE);
        emp4.setDepartment(financeDept);
        employeeRepository.save(emp4);

        Employee emp5 = new Employee();
        emp5.setFirstName("Charlie");
        emp5.setLastName("Brown");
        emp5.setEmail("charlie.brown@company.com");
        emp5.setSalary(71000.0);
        emp5.setHireDate(LocalDate.of(2021, 2, 18));
        emp5.setStatus(EmployeeStatus.ACTIVE);
        emp5.setDepartment(itDept);
        employeeRepository.save(emp5);

        System.out.println("  ✓ Created 5 employees");
    }
}
