package com.epam.hibernate.entity.inheritance.joined;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * Car - JOINED subclass
 *
 * This will create a separate CAR table with FK to VEHICLE table
 *
 * @PrimaryKeyJoinColumn: Specifies the FK column name (optional, defaults to parent's PK name)
 */
@Entity
@Table(name = "car")
@PrimaryKeyJoinColumn(name = "vehicle_id")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class Car extends VehicleJoined {

    @Column(name = "number_of_doors")
    private Integer numberOfDoors;

    @Column(name = "vehicle_type", length = 30)
    private String vehicleType; // SUV, Sedan, Hatchback, etc.

    @Column(name = "fuel_type", length = 20)
    private String fuelType; // Petrol, Diesel, Electric, Hybrid

    @Column(name = "engine_capacity")
    private Double engineCapacity;

    public Car(String brand, String model, Integer year, String color,
               Integer numberOfDoors, String vehicleType, String fuelType, Double engineCapacity) {
        super(brand, model, year, color);
        this.numberOfDoors = numberOfDoors;
        this.vehicleType = vehicleType;
        this.fuelType = fuelType;
        this.engineCapacity = engineCapacity;
    }
}
