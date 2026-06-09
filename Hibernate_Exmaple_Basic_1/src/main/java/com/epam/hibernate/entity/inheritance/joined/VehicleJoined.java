package com.epam.hibernate.entity.inheritance.joined;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * JOINED Inheritance Strategy
 *
 * Each class in the hierarchy has its own table
 * Subclass tables have FK to parent table
 *
 * Table Structure:
 *
 * VEHICLE (parent table)
 * ┌────┬──────────┬───────┬──────┐
 * │ ID │ BRAND    │ MODEL │ YEAR │
 * ├────┼──────────┼───────┼──────┤
 * │ 1  │ Toyota   │ Camry │ 2023 │
 * │ 2  │ Honda    │ CBR   │ 2024 │
 * └────┴──────────┴───────┴──────┘
 *       │
 *       ├───────────────────────────┐
 *       │                           │
 *       ▼                           ▼
 * CAR (child table)          BIKE (child table)
 * ┌────┬───────┬──────┐      ┌────┬──────────┐
 * │ ID │ DOORS │ TYPE │      │ ID │ CC       │
 * ├────┼───────┼──────┤      ├────┼──────────┤
 * │ 1  │ 4     │ SUV  │      │ 2  │ 600      │
 * └────┴───────┴──────┘      └────┴──────────┘
 *  (FK to VEHICLE.ID)         (FK to VEHICLE.ID)
 *
 * Pros:
 * - Normalized database design
 * - Supports NOT NULL constraints properly
 * - Clear separation of concerns
 * - No wasted space
 *
 * Cons:
 * - Requires JOINs for queries (slower)
 * - More complex queries
 * - Multiple tables to manage
 *
 * @Inheritance(strategy = InheritanceType.JOINED)
 * @PrimaryKeyJoinColumn: Specifies FK column in child table
 */
@Entity
@Table(name = "vehicle")
@Inheritance(strategy = InheritanceType.JOINED)
@Data
@NoArgsConstructor
@AllArgsConstructor
public abstract class VehicleJoined {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String brand;

    @Column(nullable = false, length = 50)
    private String model;

    @Column(name = "manufacture_year")
    private Integer year;

    @Column(length = 20)
    private String color;

    public VehicleJoined(String brand, String model, Integer year, String color) {
        this.brand = brand;
        this.model = model;
        this.year = year;
        this.color = color;
    }
}
