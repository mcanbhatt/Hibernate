package com.epam.hibernate;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Main Spring Boot Application for Hibernate ORM Complete Guide
 *
 * This application demonstrates:
 * - Entity mapping and annotations
 * - Entity lifecycle management
 * - EntityManager operations
 * - JPQL queries
 * - Transaction management
 * - Cascading operations
 * - Inheritance strategies (SINGLE_TABLE, JOINED, TABLE_PER_CLASS)
 *
 * @author EPAM
 */
@SpringBootApplication
@EnableTransactionManagement
public class HibernateOrmApplication {

    public static void main(String[] args) {
        SpringApplication.run(HibernateOrmApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("Hibernate ORM Application Started!");
        System.out.println("========================================");
        System.out.println("H2 Console: http://localhost:8080/h2-console");
        System.out.println("JDBC URL: jdbc:h2:mem:testdb");
        System.out.println("Username: sa");
        System.out.println("Password: (blank)");
        System.out.println("========================================\n");
    }
}
