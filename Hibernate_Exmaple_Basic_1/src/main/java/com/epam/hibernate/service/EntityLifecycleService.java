package com.epam.hibernate.service;

import com.epam.hibernate.entity.basic.Address;
import com.epam.hibernate.entity.basic.Employee;
import com.epam.hibernate.entity.basic.EmployeeStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Service demonstrating Entity Lifecycle and EntityManager operations
 *
 * Entity States:
 * 1. NEW (Transient): Not associated with EntityManager
 * 2. MANAGED (Persistent): Tracked by EntityManager, changes auto-synced
 * 3. DETACHED: Was managed but no longer tracked
 * 4. REMOVED: Scheduled for deletion
 *
 * EntityManager Operations:
 * - persist(): NEW → MANAGED (INSERT)
 * - find(): Retrieve entity (SELECT) → MANAGED
 * - merge(): DETACHED → MANAGED (UPDATE)
 * - remove(): MANAGED → REMOVED (DELETE)
 * - detach(): MANAGED → DETACHED
 * - refresh(): Reload from DB, discard changes
 * - flush(): Sync persistence context with DB
 * - clear(): Detach all entities
 */
@Service
@Transactional
public class EntityLifecycleService {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Demonstrates the complete entity lifecycle
     */
    public void demonstrateLifecycle() {
        System.out.println("\n========================================");
        System.out.println("ENTITY LIFECYCLE DEMONSTRATION");
        System.out.println("========================================\n");

        // 1. NEW STATE (Transient)
        System.out.println("1. NEW STATE:");
        Employee emp = new Employee();
        emp.setFirstName("John");
        emp.setLastName("Doe");
        emp.setEmail("john.doe" + System.currentTimeMillis() + "@example.com");
        emp.setSalary(50000.0);
        emp.setHireDate(LocalDate.now());
        emp.setStatus(EmployeeStatus.ACTIVE);
        System.out.println("   Created new Employee: " + emp.getFirstName());
        System.out.println("   Is Managed? " + entityManager.contains(emp));
        System.out.println();

        // 2. MANAGED STATE (after persist)
        System.out.println("2. MANAGED STATE (after persist):");
        entityManager.persist(emp);
        System.out.println("   Called persist()");
        System.out.println("   Is Managed? " + entityManager.contains(emp));
        System.out.println("   Employee ID: " + emp.getId());
        System.out.println();

        // Changes are automatically tracked
        System.out.println("3. AUTO-TRACKING CHANGES:");
        emp.setSalary(55000.0);
        System.out.println("   Changed salary to 55000");
        System.out.println("   No explicit update call needed!");
        entityManager.flush(); // Force sync with DB
        System.out.println("   Called flush() - changes synchronized to DB");
        System.out.println();

        // 3. DETACHED STATE
        System.out.println("4. DETACHED STATE:");
        entityManager.detach(emp);
        System.out.println("   Called detach()");
        System.out.println("   Is Managed? " + entityManager.contains(emp));
        emp.setSalary(60000.0);
        System.out.println("   Changed salary to 60000");
        System.out.println("   This change is NOT tracked!");
        System.out.println();

        // 4. MERGE (back to MANAGED)
        System.out.println("5. MERGE (DETACHED → MANAGED):");
        Employee managedEmp = entityManager.merge(emp);
        System.out.println("   Called merge()");
        System.out.println("   Original emp is managed? " + entityManager.contains(emp));
        System.out.println("   Merged emp is managed? " + entityManager.contains(managedEmp));
        System.out.println("   Merged emp salary: " + managedEmp.getSalary());
        System.out.println();

        // 5. REFRESH (reload from DB)
        System.out.println("6. REFRESH:");
        managedEmp.setSalary(70000.0);
        System.out.println("   Changed managed emp salary to 70000 (in memory)");
        entityManager.refresh(managedEmp);
        System.out.println("   Called refresh() - reloaded from DB");
        System.out.println("   Current salary: " + managedEmp.getSalary());
        System.out.println();

        // 6. REMOVED STATE
        System.out.println("7. REMOVED STATE:");
        entityManager.remove(managedEmp);
        System.out.println("   Called remove()");
        System.out.println("   Is Managed? " + entityManager.contains(managedEmp));
        System.out.println("   Entity will be deleted on transaction commit");
        System.out.println();

        System.out.println("========================================\n");
    }

    /**
     * Demonstrates persist() operation
     * NEW → MANAGED (INSERT)
     */
    public Employee demonstratePersist() {
        System.out.println("\n=== PERSIST OPERATION ===");

        Employee emp = new Employee();
        emp.setFirstName("Alice");
        emp.setLastName("Johnson");
        emp.setEmail("alice" + System.currentTimeMillis() + "@example.com");
        emp.setSalary(65000.0);
        emp.setStatus(EmployeeStatus.ACTIVE);

        System.out.println("Before persist - ID: " + emp.getId());

        entityManager.persist(emp);
        entityManager.flush(); // Force immediate INSERT

        System.out.println("After persist - ID: " + emp.getId());
        System.out.println("Entity is now MANAGED");

        return emp;
    }

    /**
     * Demonstrates find() operation
     * Retrieves entity by PK → MANAGED
     */
    public Employee demonstrateFind(Long id) {
        System.out.println("\n=== FIND OPERATION ===");

        Employee emp = entityManager.find(Employee.class, id);

        if (emp != null) {
            System.out.println("Found: " + emp.getFirstName() + " " + emp.getLastName());
            System.out.println("Is Managed? " + entityManager.contains(emp));
            return emp;
        } else {
            System.out.println("Employee not found with ID: " + id);
            return null;
        }
    }

    /**
     * Demonstrates merge() operation
     * DETACHED → MANAGED (UPDATE)
     */
    public Employee demonstrateMerge(Employee detachedEmployee) {
        System.out.println("\n=== MERGE OPERATION ===");

        System.out.println("Before merge:");
        System.out.println("  Detached emp is managed? " + entityManager.contains(detachedEmployee));

        Employee managedEmp = entityManager.merge(detachedEmployee);

        System.out.println("After merge:");
        System.out.println("  Original is managed? " + entityManager.contains(detachedEmployee));
        System.out.println("  Merged is managed? " + entityManager.contains(managedEmp));
        System.out.println("  Are they same object? " + (detachedEmployee == managedEmp));

        return managedEmp;
    }

    /**
     * Demonstrates remove() operation
     * MANAGED → REMOVED (DELETE)
     */
    public void demonstrateRemove(Long id) {
        System.out.println("\n=== REMOVE OPERATION ===");

        Employee emp = entityManager.find(Employee.class, id);

        if (emp != null) {
            System.out.println("Removing: " + emp.getFirstName());
            entityManager.remove(emp);
            System.out.println("Entity is now in REMOVED state");
            System.out.println("Will be deleted from DB on commit");
        } else {
            System.out.println("Employee not found with ID: " + id);
        }
    }

    /**
     * Demonstrates getReference() - lazy loading
     */
    public void demonstrateGetReference(Long id) {
        System.out.println("\n=== GET REFERENCE (Lazy Loading) ===");

        System.out.println("Calling getReference()...");
        Employee proxy = entityManager.getReference(Employee.class, id);
        System.out.println("Got proxy object (no DB hit yet)");

        System.out.println("Now accessing a property...");
        String name = proxy.getFirstName(); // DB hit happens here
        System.out.println("Name: " + name + " (DB query executed)");
    }

    /**
     * Demonstrates flush() operation
     * Forces synchronization with database
     */
    public void demonstrateFlush() {
        System.out.println("\n=== FLUSH OPERATION ===");

        Employee emp = new Employee();
        emp.setFirstName("Bob");
        emp.setLastName("Smith");
        emp.setEmail("bob" + System.currentTimeMillis() + "@example.com");
        emp.setSalary(58000.0);

        entityManager.persist(emp);
        System.out.println("Called persist()");
        System.out.println("Changes are queued but not yet sent to DB");

        entityManager.flush();
        System.out.println("Called flush() - SQL INSERT executed immediately");
        System.out.println("Employee ID: " + emp.getId());
    }

    /**
     * Demonstrates clear() operation
     * Detaches all entities
     */
    public void demonstrateClear() {
        System.out.println("\n=== CLEAR OPERATION ===");

        Employee emp1 = new Employee();
        emp1.setFirstName("Charlie");
        emp1.setLastName("Brown");
        emp1.setEmail("charlie" + System.currentTimeMillis() + "@example.com");
        emp1.setSalary(52000.0);
        entityManager.persist(emp1);

        Employee emp2 = new Employee();
        emp2.setFirstName("Diana");
        emp2.setLastName("Prince");
        emp2.setEmail("diana" + System.currentTimeMillis() + "@example.com");
        emp2.setSalary(61000.0);
        entityManager.persist(emp2);

        System.out.println("Persisted 2 employees");
        System.out.println("emp1 is managed? " + entityManager.contains(emp1));
        System.out.println("emp2 is managed? " + entityManager.contains(emp2));

        entityManager.clear();
        System.out.println("\nCalled clear()");
        System.out.println("emp1 is managed? " + entityManager.contains(emp1));
        System.out.println("emp2 is managed? " + entityManager.contains(emp2));
        System.out.println("All entities are now DETACHED");
    }

    /**
     * Demonstrates cascading operations
     */
    public void demonstrateCascading() {
        System.out.println("\n=== CASCADING OPERATIONS ===");

        // Create employee with address
        Employee emp = new Employee();
        emp.setFirstName("Eva");
        emp.setLastName("Green");
        emp.setEmail("eva" + System.currentTimeMillis() + "@example.com");
        emp.setSalary(67000.0);

        Address address = new Address();
        address.setStreet("123 Main St");
        address.setCity("New York");
        address.setState("NY");
        address.setZipCode("10001");
        address.setCountry("USA");

        emp.setAddress(address);

        System.out.println("Persisting employee with address...");
        entityManager.persist(emp);
        entityManager.flush();

        System.out.println("Employee persisted with ID: " + emp.getId());
        System.out.println("Address persisted with ID: " + address.getId());
        System.out.println("CASCADE.ALL propagated persist() to address!");
    }
}
