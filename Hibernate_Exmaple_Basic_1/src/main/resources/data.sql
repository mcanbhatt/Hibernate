-- Sample Data for Hibernate ORM Complete Guide
-- This file is automatically executed when the application starts

-- Insert Departments
INSERT INTO departments (id, name, description, location) VALUES
(1, 'IT', 'Information Technology Department', 'New York'),
(2, 'HR', 'Human Resources Department', 'Chicago'),
(3, 'Finance', 'Finance and Accounting Department', 'Boston'),
(4, 'Marketing', 'Marketing and Sales Department', 'San Francisco');

-- Insert Addresses
INSERT INTO addresses (id, street, city, state, zip_code, country) VALUES
(1, '123 Main St', 'New York', 'NY', '10001', 'USA'),
(2, '456 Oak Ave', 'Chicago', 'IL', '60601', 'USA'),
(3, '789 Pine Rd', 'Boston', 'MA', '02101', 'USA'),
(4, '321 Elm St', 'San Francisco', 'CA', '94101', 'USA'),
(5, '654 Maple Dr', 'New York', 'NY', '10002', 'USA');

-- Insert Employees
INSERT INTO employees (id, first_name, last_name, email, salary, hire_date, status, department_id, address_id) VALUES
(1, 'John', 'Doe', 'john.doe@company.com', 75000.00, '2020-01-15', 'ACTIVE', 1, 1),
(2, 'Jane', 'Smith', 'jane.smith@company.com', 82000.00, '2019-03-20', 'ACTIVE', 1, 2),
(3, 'Bob', 'Johnson', 'bob.johnson@company.com', 65000.00, '2021-06-10', 'ACTIVE', 2, 3),
(4, 'Alice', 'Williams', 'alice.williams@company.com', 78000.00, '2020-09-05', 'ACTIVE', 3, 4),
(5, 'Charlie', 'Brown', 'charlie.brown@company.com', 71000.00, '2021-02-18', 'ACTIVE', 1, 5),
(6, 'Diana', 'Davis', 'diana.davis@company.com', 55000.00, '2022-01-10', 'ON_LEAVE', 2, NULL),
(7, 'Eve', 'Miller', 'eve.miller@company.com', 88000.00, '2018-11-22', 'ACTIVE', 3, NULL),
(8, 'Frank', 'Wilson', 'frank.wilson@company.com', 72000.00, '2020-07-30', 'ACTIVE', 4, NULL);

-- Insert Single Table Inheritance (Payment) examples
INSERT INTO payment_single_table (id, payment_type, amount, payment_date, description, card_number, card_holder_name, cvv, expiry_month, expiry_year, currency, received_by, receipt_number) VALUES
(1, 'CREDIT_CARD', 150.00, '2024-01-15 10:30:00', 'Product Purchase', '1234-5678-9012-3456', 'John Doe', '123', 12, 2026, NULL, NULL, NULL),
(2, 'CASH', 75.50, '2024-01-16 14:45:00', 'Service Payment', NULL, NULL, NULL, NULL, NULL, 'USD', 'Alice Johnson', 'RCP-001'),
(3, 'CREDIT_CARD', 299.99, '2024-01-17 09:15:00', 'Subscription', '9876-5432-1098-7654', 'Jane Smith', '456', 6, 2027, NULL, NULL, NULL),
(4, 'CASH', 120.00, '2024-01-18 16:20:00', 'Consultation Fee', NULL, NULL, NULL, NULL, NULL, 'USD', 'Bob Wilson', 'RCP-002');

-- Insert Joined Inheritance (Vehicle) examples
INSERT INTO vehicle (id, brand, model, manufacture_year, color) VALUES
(1, 'Toyota', 'Camry', 2023, 'Silver'),
(2, 'Honda', 'CBR', 2024, 'Red'),
(3, 'Tesla', 'Model 3', 2024, 'White'),
(4, 'Yamaha', 'R15', 2023, 'Blue');

INSERT INTO car (vehicle_id, number_of_doors, vehicle_type, fuel_type, engine_capacity) VALUES
(1, 4, 'Sedan', 'Petrol', 2.5),
(3, 4, 'Sedan', 'Electric', NULL);

INSERT INTO bike (vehicle_id, engine_cc, bike_type, has_abs, gear_count) VALUES
(2, 600, 'Sports', TRUE, 6),
(4, 155, 'Sports', TRUE, 6);

-- Note: Table Per Class inheritance data is not pre-inserted as it uses GenerationType.TABLE
-- which requires a separate hibernate_sequences table that's created at runtime
