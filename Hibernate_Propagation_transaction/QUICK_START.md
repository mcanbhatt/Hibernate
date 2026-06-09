# Quick Start Guide

Get the Hibernate Transaction Demo running in 5 minutes!

## Prerequisites
- Java 17+
- Maven 3.6+

## Setup (3 Steps)

### 1. Navigate to Project
```bash
cd /c/Users/NaveenBhatt/Project/EPAM/Hibernate
```

### 2. Build the Project
```bash
mvn clean install
```

### 3. Run the Application
```bash
mvn spring-boot:run
```

Wait for: `Transaction Demo Application Started Successfully!`

## Quick Tests

### Test the API
```bash
# Initialize demo data
curl -X POST http://localhost:8080/api/propagation/init
curl -X POST http://localhost:8080/api/isolation/init
curl -X POST http://localhost:8080/api/relationships/init

# Test transaction propagation
curl "http://localhost:8080/api/propagation/required?accountNumber=ACC001&amount=100"

# Test transaction isolation
curl "http://localhost:8080/api/isolation/serializable?accountNumber=ISO001"

# Test relationships
curl "http://localhost:8080/api/relationships/customer-with-address/1"
```

### Run Tests
```bash
# Run all tests (207 tests)
mvn test

# Run specific layer
mvn test -Dtest=*RepositoryTest  # 107 tests
mvn test -Dtest=*ServiceTest     # 56 tests
mvn test -Dtest=*ControllerTest  # 46 tests
```

## Access H2 Console

1. Open: `http://localhost:8080/h2-console`
2. JDBC URL: `jdbc:h2:mem:transactiondb`
3. Username: `sa`
4. Password: (empty)

## Project Structure

```
EPAM/Hibernate/
├── src/main/java/           # 23 source files
│   ├── entity/              # 8 entities
│   ├── repository/          # 8 repositories
│   ├── service/             # 3 services
│   └── controller/          # 3 controllers
└── src/test/java/           # 15 test files
    ├── repository/          # 8 repository tests
    ├── service/             # 3 service tests
    └── controller/          # 3 controller tests
```

## What's Included

### ✅ Transaction Propagation (7 Levels)
REQUIRED, REQUIRES_NEW, NESTED, MANDATORY, SUPPORTS, NOT_SUPPORTED, NEVER

### ✅ Transaction Isolation (4 Levels)
READ_UNCOMMITTED, READ_COMMITTED, REPEATABLE_READ, SERIALIZABLE

### ✅ Entity Relationships (All Types)
- **@OneToOne** - Customer ↔ Address
- **@OneToMany** - Customer → Orders, Order → OrderItems
- **@ManyToMany** - Product ↔ Category

### ✅ Comprehensive Tests (95% Coverage)
- 207 test methods
- 4,668 lines of test code
- Repository, Service, Controller, and Integration tests

## Next Steps

📖 **[README.md](README.md)** - Complete documentation
🧪 **[TESTING_GUIDE.md](TESTING_GUIDE.md)** - Testing guide
📊 **[TEST_COVERAGE_SUMMARY.md](TEST_COVERAGE_SUMMARY.md)** - Test details

## Success Indicators

✅ Application starts on port 8080
✅ All 207 tests pass
✅ H2 console accessible
✅ API endpoints respond correctly

**Happy Coding! 🚀**
