# Troubleshooting Guide - Hibernate ORM Project

## ✅ ISSUE FIXED: data.sql Execution Error

### Problem Description
```
Error creating bean with name 'dataSourceScriptDatabaseInitializer'
Failed to execute SQL script statement #1 of file [.../data.sql]
INSERT INTO departments (id, name, description, location) VALUES ...
```

### Root Cause
In **Spring Boot 2.5+**, the default behavior changed. `data.sql` was executing **before** Hibernate created the database schema, causing the INSERT statements to fail because the tables didn't exist yet.

### ✅ Solution Applied

Added this property to `application.properties`:

```properties
spring.jpa.defer-datasource-initialization=true
```

This ensures:
1. Hibernate creates the schema first (via `spring.jpa.hibernate.ddl-auto=create-drop`)
2. Then `data.sql` executes and inserts the sample data

### How to Verify the Fix

1. **Clean and rebuild:**
   ```bash
   mvn clean install
   ```

2. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```

3. **Look for success messages in console:**
   ```
   Hibernate: create table departments ...
   Hibernate: create table employees ...
   ScriptUtils: Executing SQL script from file [.../data.sql]
   ========================================
   Hibernate ORM Application Started!
   ========================================
   ```

---

## Alternative Solutions

If you still face issues, here are alternative approaches:

### Option 1: Use import.sql Instead of data.sql

Hibernate automatically runs `import.sql` after schema creation.

**Steps:**
1. Rename `data.sql` to `import.sql`
2. Remove the `spring.jpa.defer-datasource-initialization` property
3. Keep `spring.jpa.hibernate.ddl-auto=create-drop`

**Pros:** 
- Hibernate-native solution
- Always runs after schema creation
- No timing issues

**Cons:** 
- Only works with Hibernate
- Not Spring Boot standard

### Option 2: Split Multi-Row INSERTs

Some databases have issues with multi-row INSERT syntax.

**Change this:**
```sql
INSERT INTO departments (id, name, description, location) VALUES
(1, 'IT', 'Information Technology Department', 'New York'),
(2, 'HR', 'Human Resources Department', 'Chicago'),
(3, 'Finance', 'Finance and Accounting Department', 'Boston');
```

**To this:**
```sql
INSERT INTO departments (id, name, description, location) VALUES (1, 'IT', 'Information Technology Department', 'New York');
INSERT INTO departments (id, name, description, location) VALUES (2, 'HR', 'Human Resources Department', 'Chicago');
INSERT INTO departments (id, name, description, location) VALUES (3, 'Finance', 'Finance and Accounting Department', 'Boston');
```

### Option 3: Load Data Programmatically

Create a `@Component` class that runs after startup:

```java
@Component
public class DataLoader implements CommandLineRunner {
    
    @Autowired
    private DepartmentRepository departmentRepository;
    
    @Override
    public void run(String... args) throws Exception {
        if (departmentRepository.count() == 0) {
            Department it = new Department("IT", "Information Technology Department", "New York");
            Department hr = new Department("HR", "Human Resources Department", "Chicago");
            departmentRepository.saveAll(Arrays.asList(it, hr));
        }
    }
}
```

### Option 4: Disable data.sql Completely

If you want to start with an empty database:

**In application.properties:**
```properties
spring.sql.init.mode=never
```

---

## Common Issues & Solutions

### Issue: "Table already exists" Error

**Cause:** Schema not being recreated on restart

**Solution:**
```properties
# Make sure this is set
spring.jpa.hibernate.ddl-auto=create-drop
```

### Issue: Unique Constraint Violation on ID

**Cause:** H2 auto-increment conflicts with manually set IDs in data.sql

**Solution 1:** Remove explicit ID values from INSERT statements
```sql
-- Instead of:
INSERT INTO departments (id, name, description, location) VALUES (1, 'IT', '...', 'New York');

-- Use:
INSERT INTO departments (name, description, location) VALUES ('IT', '...', 'New York');
```

**Solution 2:** Reset sequence after manual inserts (H2 specific)
```sql
-- At end of data.sql
ALTER SEQUENCE DEPARTMENTS_SEQ RESTART WITH 100;
ALTER SEQUENCE EMPLOYEES_SEQ RESTART WITH 100;
```

### Issue: Data Not Loading in H2 Console

**Cause:** Transaction not committed or data.sql not executed

**Solution:**
1. Check console logs for "Executing SQL script from file"
2. Verify `spring.jpa.defer-datasource-initialization=true` is set
3. Check `spring.sql.init.mode` is not set to `never`

### Issue: Foreign Key Constraint Violation

**Cause:** Data insertion order (child before parent)

**Solution:** Ensure correct order in data.sql:
1. First insert parent tables (departments, addresses)
2. Then insert child tables (employees)

```sql
-- Correct order:
INSERT INTO departments ...;  -- Parent first
INSERT INTO addresses ...;     -- Parent first
INSERT INTO employees ...;     -- Child last (references departments & addresses)
```

---

## Debugging Tips

### 1. Enable Detailed SQL Logging

Already configured in `application.properties`:
```properties
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
logging.level.org.hibernate.SQL=DEBUG
```

Watch console to see exact SQL being executed.

### 2. Check H2 Console

1. Go to: http://localhost:8080/h2-console
2. JDBC URL: `jdbc:h2:mem:testdb`
3. Username: `sa`, Password: (blank)
4. Run queries to verify data:
   ```sql
   SELECT * FROM departments;
   SELECT * FROM employees;
   ```

### 3. Verify Tables Were Created

Check console for Hibernate schema creation:
```
Hibernate: create table departments (...)
Hibernate: create table employees (...)
Hibernate: create table addresses (...)
```

### 4. Check Data Loading

Look for this in console:
```
ScriptUtils : Executing SQL script from file [.../data.sql]
ScriptUtils : Executed SQL script from file [.../data.sql] in X ms.
```

---

## Quick Test After Fix

```bash
# 1. Clean build
mvn clean package

# 2. Run application
mvn spring-boot:run

# 3. Test API
curl http://localhost:8080/api/employees

# Should return 8 employees with sample data
```

Expected response:
```json
[
  {
    "id": 1,
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@company.com",
    "salary": 75000.00,
    "status": "ACTIVE"
  },
  ...
]
```

---

## Configuration Summary

### Current Working Configuration

**application.properties:**
```properties
# Schema creation
spring.jpa.hibernate.ddl-auto=create-drop

# CRITICAL FIX: Defer data.sql until after schema creation
spring.jpa.defer-datasource-initialization=true

# H2 Database
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.username=sa
spring.datasource.password=

# Show SQL
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

---

## Still Having Issues?

### Check List:
- [ ] Added `spring.jpa.defer-datasource-initialization=true`
- [ ] Set `spring.jpa.hibernate.ddl-auto=create-drop`
- [ ] Ran `mvn clean install`
- [ ] Checked console logs for errors
- [ ] Verified H2 database settings
- [ ] Data.sql file exists in `src/main/resources/`

### Get More Help:
1. Check full error stack trace in console
2. Verify Java version: `java -version` (should be 17+)
3. Verify Maven version: `mvn -version` (should be 3.6+)
4. Check if port 8080 is available: `netstat -ano | findstr :8080`

---

## Summary

✅ **Issue:** data.sql executing before schema creation  
✅ **Fix:** Added `spring.jpa.defer-datasource-initialization=true`  
✅ **Result:** Schema created first, then data loaded  
✅ **Status:** **RESOLVED**

**Your application should now start successfully!** 🎉
