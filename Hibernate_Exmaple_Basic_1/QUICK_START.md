# Quick Start Guide - Hibernate ORM Project

## 🚀 5-Minute Setup

### Step 1: Build the Project
```bash
cd C:\Users\NaveenBhatt\Project\EPAM\SQL_Exmaple
mvn clean install
```

### Step 2: Run the Application
```bash
mvn spring-boot:run
```

### Step 3: Verify Application Started
Look for this in console:
```
========================================
Hibernate ORM Application Started!
========================================
H2 Console: http://localhost:8080/h2-console
```

---

## 📍 Quick Access Links

| Resource | URL |
|----------|-----|
| **H2 Database Console** | http://localhost:8080/h2-console |
| **API Base URL** | http://localhost:8080/api/employees |
| **Get All Employees** | http://localhost:8080/api/employees |
| **Lifecycle Demo** | http://localhost:8080/api/employees/demo/lifecycle |

---

## 🎯 Quick Tests

### 1. View All Employees
```bash
curl http://localhost:8080/api/employees
```

### 2. Create New Employee
```bash
curl -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Smith",
    "email": "john.smith@example.com",
    "salary": 75000,
    "status": "ACTIVE"
  }'
```

### 3. Get Average Salary
```bash
curl http://localhost:8080/api/employees/salary/average
```

### 4. Find High Earners (> 70000)
```bash
curl http://localhost:8080/api/employees/salary/greater-than/70000
```

### 5. Entity Lifecycle Demo (Check Console!)
```bash
curl http://localhost:8080/api/employees/demo/lifecycle
```

---

## 🗄️ Database Access

### H2 Console
1. Open: http://localhost:8080/h2-console
2. **JDBC URL**: `jdbc:h2:mem:testdb`
3. **Username**: `sa`
4. **Password**: (leave blank)
5. Click **Connect**

### Sample Queries to Try

```sql
-- View all employees
SELECT * FROM employees;

-- View departments with employee count
SELECT d.name, COUNT(e.id) as employee_count
FROM departments d
LEFT JOIN employees e ON d.id = e.department_id
GROUP BY d.name;

-- View employee salaries
SELECT first_name, last_name, salary, status
FROM employees
ORDER BY salary DESC;

-- View payment types (Single Table Inheritance)
SELECT payment_type, amount, payment_date, description
FROM payment_single_table;

-- View vehicles (Joined Inheritance)
SELECT v.id, v.brand, v.model, v.manufacture_year
FROM vehicle v;
```

---

## 📊 What's Included?

### Sample Data (Pre-loaded)
- ✅ 4 Departments (IT, HR, Finance, Marketing)
- ✅ 8 Employees with various salaries
- ✅ 5 Addresses
- ✅ 4 Payments (Credit Card & Cash)
- ✅ 4 Vehicles (Cars & Bikes)

### Entity Relationships
```
Department 1──* Employee 1──1 Address
```

### Inheritance Examples
- **SINGLE_TABLE**: Payment → CreditCardPayment, CashPayment
- **JOINED**: Vehicle → Car, Bike
- **TABLE_PER_CLASS**: Product → Book, Electronics

---

## 🔍 Explore the Code

### Key Files to Check

1. **Entities**:
   - `src/main/java/com/epam/hibernate/entity/basic/Employee.java`
   - `src/main/java/com/epam/hibernate/entity/basic/Department.java`

2. **Services**:
   - `src/main/java/com/epam/hibernate/service/EntityLifecycleService.java`
   - `src/main/java/com/epam/hibernate/service/EmployeeService.java`

3. **Controller**:
   - `src/main/java/com/epam/hibernate/controller/EmployeeController.java`

4. **Configuration**:
   - `src/main/resources/application.properties`

---

## 🎓 Learning Flow

### Beginner Level
1. Run the application
2. Access H2 console and view tables
3. Test basic CRUD operations
4. Run lifecycle demo

### Intermediate Level
1. Explore JPQL queries
2. Test different endpoints
3. Understand transaction management
4. Review cascading operations

### Advanced Level
1. Study inheritance strategies
2. Analyze generated SQL queries
3. Optimize queries with JOIN FETCH
4. Implement custom queries

---

## 🐛 Troubleshooting

### Port 8080 Already in Use
```properties
# Change port in application.properties
server.port=8081
```

### Database Connection Issues
```properties
# Verify H2 settings
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.username=sa
spring.datasource.password=
```

### Build Fails
```bash
# Clean and rebuild
mvn clean install -U
```

---

## 📚 Next Steps

1. **Read the Complete Guide**: `HIBERNATE_ORM_COMPLETE_GUIDE.md`
2. **Explore All Endpoints**: Check `README.md` for full API list
3. **Modify Code**: Try creating your own entities
4. **Switch Database**: Configure MySQL/PostgreSQL

---

## 💡 Tips

- 🔍 **Check Console Logs**: Hibernate shows all SQL queries
- 📊 **Use H2 Console**: Great for debugging
- 🧪 **Test Endpoints**: Use cURL or Postman
- 📖 **Read Comments**: Code is heavily documented
- 🎯 **Start Simple**: Master basics before advanced topics

---

**Ready to Learn Hibernate ORM? Start Now! 🚀**
