package com.epam.hibernate.entity.inheritance.tableperclass;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * TABLE_PER_CLASS Inheritance Strategy
 *
 * Each concrete class has its own table with ALL fields (including inherited)
 * No shared table for parent class
 *
 * Table Structure:
 *
 * BOOK (complete table)
 * ┌────┬──────────┬───────┬───────┬───────┬───────────┐
 * │ ID │ NAME     │ PRICE │ DATE  │ ISBN  │ AUTHOR    │
 * ├────┼──────────┼───────┼───────┼───────┼───────────┤
 * │ 1  │ Java101  │ 29.99 │ ...   │ 123.. │ John Doe  │
 * └────┴──────────┴───────┴───────┴───────┴───────────┘
 *
 * ELECTRONICS (complete table)
 * ┌────┬──────────┬───────┬───────┬──────────┬──────────┐
 * │ ID │ NAME     │ PRICE │ DATE  │ WARRANTY │ BRAND    │
 * ├────┼──────────┼───────┼───────┼──────────┼──────────┤
 * │ 2  │ Laptop   │ 999.9 │ ...   │ 2 years  │ Dell     │
 * └────┴──────────┴───────┴───────┴──────────┴──────────┘
 *
 * Pros:
 * - No joins required
 * - Each table is independent
 * - Good for queries on specific subclass
 * - Simple for bulk operations on one type
 *
 * Cons:
 * - Polymorphic queries require UNION (slow)
 * - Data duplication (inherited fields in each table)
 * - Cannot use IDENTITY generation strategy
 * - Schema changes to parent require updating all tables
 *
 * IMPORTANT: Must use GenerationType.TABLE or GenerationType.AUTO
 * (IDENTITY doesn't work across multiple tables)
 */
@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
@Data
@NoArgsConstructor
@AllArgsConstructor
public abstract class ProductTablePerClass {

    @Id
    @GeneratedValue(strategy = GenerationType.TABLE)  // Cannot use IDENTITY!
    private Long id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false)
    private Double price;

    @Column(name = "release_date")
    private LocalDate releaseDate;

    @Column(length = 500)
    private String description;

    public ProductTablePerClass(String name, Double price, LocalDate releaseDate, String description) {
        this.name = name;
        this.price = price;
        this.releaseDate = releaseDate;
        this.description = description;
    }
}
