# Hibernate ORM Complete Guide - Spring Boot Project

## 📋 Table of Contents
1. [Overview](#overview)
2. [Project Structure](#project-structure)
3. [Technologies Used](#technologies-used)
4. [Setup and Installation](#setup-and-installation)
5. [Running the Application](#running-the-application)
6. [API Endpoints](#api-endpoints)
7. [Concepts Covered](#concepts-covered)
8. [Architecture Diagrams](#architecture-diagrams)
9. [Code Examples](#code-examples)
10. [Testing](#testing)

---

## 🎯 Overview

This is a comprehensive Spring Boot application demonstrating all core concepts of Hibernate ORM and JPA. The project includes:

- Complete entity lifecycle management
- All JPA annotations with examples
- EntityManager operations (persist, find, merge, remove)
- JPQL queries (basic, joins, aggregates, subqueries)
- Transaction management with different propagation and isolation levels
- Cascading operations (CascadeType.ALL, orphan removal)
- Three inheritance strategies (SINGLE_TABLE, JOINED, TABLE_PER_CLASS)
- RESTful API endpoints for testing
- Well-documented code with detailed comments

---

## 📁 Project Structure

```
SQL_Exmaple/
├── pom.xml                                    # Maven dependencies
├── README.md                                  # This file
├── HIBERNATE_ORM_COMPLETE_GUIDE.md           # Detailed documentation
└── src/
    ├── main/
    │   ├── java/com/epam/hibernate/
    │   │   ├── HibernateOrmApplication.java           # Main application class
    │   │   ├── entity/
    │   │   │   ├── basic/
    │   │   │   │   ├── Employee.java                  # Basic entity with lifecycle callbacks
    │   │   │   │   ├── EmployeeStatus.java            # Enum for @Enumerated
    │   │   │   │   ├── Department.java                # One-to-Many relationship, cascading
    │   │   │   │   └── Address.java                   # One-to-One relationship
    │   │   │   └── inheritance/
    │   │   │       ├── singletable/
    │   │   │       │   ├── PaymentSingleTable.java    # SINGLE_TABLE parent
    │   │   │       │   ├── CreditCardPayment.java     # Subclass
    │   │   │       │   └── CashPayment.java           # Subclass
    │   │   │       ├── joined/
    │   │   │       │   ├── VehicleJoined.java         # JOINED parent
    │   │   │       │   ├── Car.java                   # Subclass
    │   │   │       │   └── Bike.java                  # Subclass
    │   │   │       └── tableperclass/
    │   │   │           ├── ProductTablePerClass.java  # TABLE_PER_CLASS parent
    │   │   │           ├── Book.java                  # Subclass
    │   │   │           └── Electronics.java           # Subclass
    │   │   ├── repository/
    │   │   │   ├── EmployeeRepository.java            # Spring Data JPA repository
    │   │   │   └── DepartmentRepository.java          # Repository with custom queries
    │   │   ├── service/
    │   │   │   ├── EntityLifecycleService.java        # Entity lifecycle demonstrations
    │   │   │   ├── EmployeeService.java               # JPQL queries, transactions
    │   │   │   └── DepartmentService.java             # Cascading operations
    │   │   └── controller/
    │   │       └── EmployeeController.java            # REST API endpoints
    │   └── resources/
    │       ├── application.properties                  # Configuration
    │       └── data.sql                                # Sample data
    └── test/
        └── java/com/epam/hibernate/
            └── HibernateOrmApplicationTests.java      # Tests
```

---

## 🛠 Technologies Used

- **Java**: 17
- **Spring Boot**: 3.2.0
- **Spring Data JPA**: Included with Spring Boot Starter
- **Hibernate**: 6.x (included with Spring Boot)
- **Database**: 
  - H2 (In-memory, for development)
  - MySQL (optional, for production)
  - PostgreSQL (optional, for production)
- **Lombok**: Reduces boilerplate code
- **Maven**: Build tool

---

## 📥 Setup and Installation

### Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- IDE (IntelliJ IDEA, Eclipse, or VS Code)

### Installation Steps

1. **Clone or download the project**
   ```bash
   cd C:\Users\NaveenBhatt\Project\EPAM\SQL_Exmaple
   ```

2. **Build the project**
   ```bash
   mvn clean install
   ```

3. **Configure database** (Optional)
   - By default, H2 in-memory database is used
   - To use MySQL or PostgreSQL, edit `src/main/resources/application.properties`

---

## 🚀 Running the Application

### Option 1: Using Maven
```bash
mvn spring-boot:run
```

### Option 2: Using IDE
- Run `HibernateOrmApplication.java` as Java Application

### Option 3: Using JAR
```bash
mvn clean package
java -jar target/hibernate-orm-complete-1.0.0.jar
```

### Verify Application is Running

The application will start on `http://localhost:8080`

Console output will show:
```
========================================
Hibernate ORM Application Started!
========================================
H2 Console: http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:testdb
Username: sa
Password: (blank)
========================================
```

---

## 🌐 API Endpoints

### Employee CRUD Operations

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/employees` | Get all employees |
| GET | `/api/employees/{id}` | Get employee by ID |
| POST | `/api/employees` | Create new employee |
| PUT | `/api/employees/{id}` | Update employee |
| DELETE | `/api/employees/{id}` | Delete employee |

### JPQL Query Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/employees/salary/greater-than/{salary}` | Find by salary > value |
| GET | `/api/employees/department/{name}` | Find by department name |
| GET | `/api/employees/salary/average` | Get average salary |
| GET | `/api/employees/salary/max` | Get maximum salary |
| GET | `/api/employees/count` | Count all employees |
| GET | `/api/employees/salary/above-average` | Find above avg salary |
| GET | `/api/employees/search?name={pattern}` | Search by name pattern |
| GET | `/api/employees/page?page={p}&size={s}` | Get with pagination |
| GET | `/api/employees/statistics/department` | Department statistics |
| PUT | `/api/employees/raise?percentage={p}` | Give raise to all |

### Entity Lifecycle Demonstrations

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/employees/demo/lifecycle` | Complete lifecycle demo |
| GET | `/api/employees/demo/persist` | Persist operation demo |
| GET | `/api/employees/demo/find/{id}` | Find operation demo |
| GET | `/api/employees/demo/flush` | Flush operation demo |
| GET | `/api/employees/demo/cascade` | Cascading demo |

### Example cURL Commands

```bash
# Get all employees
curl http://localhost:8080/api/employees

# Create employee
curl -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Test",
    "lastName": "User",
    "email": "test@example.com",
    "salary": 60000,
    "status": "ACTIVE"
  }'

# Find employees earning > 70000
curl http://localhost:8080/api/employees/salary/greater-than/70000

# Get average salary
curl http://localhost:8080/api/employees/salary/average

# Demonstrate entity lifecycle
curl http://localhost:8080/api/employees/demo/lifecycle
```

---

## 📚 Concepts Covered

### 1. ORM Basics
- What is ORM?
- Mapping classes to tables
- Benefits of using ORM

### 2. JPA Annotations
- `@Entity`, `@Table`
- `@Id`, `@GeneratedValue`
- `@Column` with various properties
- `@OneToOne`, `@OneToMany`, `@ManyToOne`, `@ManyToMany`
- `@Temporal`, `@Enumerated`, `@Transient`
- Lifecycle callbacks: `@PrePersist`, `@PostPersist`, etc.

### 3. Entity Lifecycle States
- **NEW (Transient)**: Created with `new` keyword
- **MANAGED (Persistent)**: Tracked by EntityManager
- **DETACHED**: No longer tracked
- **REMOVED**: Scheduled for deletion

### 4. EntityManager Operations
- `persist()`: NEW → MANAGED
- `find()`: Retrieve entity
- `merge()`: DETACHED → MANAGED
- `remove()`: Delete entity
- `detach()`, `refresh()`, `flush()`, `clear()`

### 5. JPQL (Java Persistence Query Language)
- Basic queries
- JOIN queries
- Aggregate functions
- Subqueries
- Named queries
- Pagination
- Bulk operations

### 6. Transactions
- `@Transactional` annotation
- Propagation levels (REQUIRED, REQUIRES_NEW, etc.)
- Isolation levels (READ_COMMITTED, SERIALIZABLE, etc.)
- Rollback strategies
- Programmatic transactions

### 7. Cascading Operations
- `CascadeType.PERSIST`
- `CascadeType.MERGE`
- `CascadeType.REMOVE`
- `CascadeType.REFRESH`
- `CascadeType.DETACH`
- `CascadeType.ALL`
- Orphan removal

### 8. Inheritance Strategies

#### SINGLE_TABLE
- All classes in one table
- Uses discriminator column
- Pros: Fast queries, no joins
- Cons: NULL columns, wide table

#### JOINED
- Each class has its own table
- Joined via foreign keys
- Pros: Normalized, no NULL issues
- Cons: Requires joins, slower

#### TABLE_PER_CLASS
- Each concrete class has complete table
- No shared parent table
- Pros: No joins for specific type
- Cons: UNION for polymorphic queries

---

## 🏗 Architecture Diagrams

### Entity Lifecycle

```
┌──────────────┐
│     NEW      │  ← new Employee()
│  (Transient) │
└───────┬──────┘
        │
        │ persist()
        ▼
┌──────────────┐
│   MANAGED    │  ← Changes auto-tracked
│ (Persistent) │
└───────┬──────┘
        │
        ├──────────────────┐
        │                  │
        │ remove()         │ detach()
        ▼                  ▼
┌──────────────┐    ┌──────────────┐
│   REMOVED    │    │   DETACHED   │
└──────────────┘    └──────┬───────┘
                           │
                           │ merge()
                           ▼
                    ┌──────────────┐
                    │   MANAGED    │
                    └──────────────┘
```

### Hibernate Architecture

```
┌────────────────────────────────────┐
│      Application Layer             │
└────────────┬───────────────────────┘
             │
┌────────────▼───────────────────────┐
│  EntityManagerFactory              │
└────────────┬───────────────────────┘
             │
┌────────────▼───────────────────────┐
│  EntityManager                     │
└────────────┬───────────────────────┘
             │
┌────────────▼───────────────────────┐
│  Persistence Context               │
│  (First-level cache)               │
└────────────┬───────────────────────┘
             │
┌────────────▼───────────────────────┐
│  Hibernate Core                    │
│  (Query Processor, JDBC Pool)      │
└────────────┬───────────────────────┘
             │
┌────────────▼───────────────────────┐
│  Database (H2/MySQL/PostgreSQL)    │
└────────────────────────────────────┘
```

### Relationship Mappings

```
One-to-One:
Employee 1───1 Address

One-to-Many:
Department 1───* Employee

Many-to-One:
Employee *───1 Department

Many-to-Many:
Student *───* Course
```

---

## 💡 Code Examples

### Creating an Entity

```java
@Entity
@Table(name = "employees")
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 50)
    private String firstName;
    
    @ManyToOne
    @JoinColumn(name = "department_id")
    private Department department;
}
```

### JPQL Query

```java
String jpql = "SELECT e FROM Employee e WHERE e.salary > :salary";
TypedQuery<Employee> query = entityManager.createQuery(jpql, Employee.class);
query.setParameter("salary", 50000.0);
List<Employee> employees = query.getResultList();
```

### Transaction Management

```java
@Transactional(
    propagation = Propagation.REQUIRED,
    isolation = Isolation.READ_COMMITTED,
    rollbackFor = Exception.class
)
public Employee createEmployee(Employee emp) {
    entityManager.persist(emp);
    return emp;
}
```

### Cascading Operations

```java
@OneToMany(
    mappedBy = "department",
    cascade = CascadeType.ALL,
    orphanRemoval = true
)
private List<Employee> employees;

// Persist department will cascade to all employees
entityManager.persist(department);
```

---

## 🧪 Testing

### Access H2 Console

1. Open browser: `http://localhost:8080/h2-console`
2. JDBC URL: `jdbc:h2:mem:testdb`
3. Username: `sa`
4. Password: (leave blank)
5. Click "Connect"

### View Generated SQL

Check console logs to see all SQL queries generated by Hibernate:
```
Hibernate: 
    insert 
    into
        employees
        (first_name, last_name, email, salary, hire_date, status, department_id, address_id) 
    values
        (?, ?, ?, ?, ?, ?, ?, ?)
```

### Test Entity Lifecycle

```bash
curl http://localhost:8080/api/employees/demo/lifecycle
```

Check console for detailed lifecycle state transitions.

---

## 📖 Additional Documentation

For detailed explanations with diagrams, see:
- **HIBERNATE_ORM_COMPLETE_GUIDE.md** - Complete guide with all concepts

---

## 🎓 Learning Path

1. **Start with basics**: Run the application and explore H2 console
2. **Test CRUD operations**: Use cURL or Postman to test endpoints
3. **Entity lifecycle**: Run lifecycle demos and observe console logs
4. **JPQL queries**: Test different query endpoints
5. **Transactions**: Understand propagation and isolation
6. **Cascading**: Test cascade operations with Department/Employee
7. **Inheritance**: Query different inheritance strategies

---

## 📞 Support

For questions or issues:
- Check console logs for errors
- Review `application.properties` for configuration
- Verify H2 console connection
- Ensure Java 17+ is installed

---

## 📝 Summary

This project provides a complete, production-ready example of Hibernate ORM with:
- ✅ All JPA annotations demonstrated
- ✅ Complete entity lifecycle management
- ✅ Comprehensive JPQL examples
- ✅ Transaction management patterns
- ✅ All three inheritance strategies
- ✅ Cascading operations
- ✅ RESTful API for testing
- ✅ Well-documented code
- ✅ Ready to run with H2
- ✅ Configurable for MySQL/PostgreSQL

**Happy Learning! 🚀**
