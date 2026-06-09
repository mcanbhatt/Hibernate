package com.epam.hibernate.entity.inheritance.joined;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * Bike - JOINED subclass
 *
 * This will create a separate BIKE table with FK to VEHICLE table
 */
@Entity
@Table(name = "bike")
@PrimaryKeyJoinColumn(name = "vehicle_id")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class Bike extends VehicleJoined {

    @Column(name = "engine_cc")
    private Integer engineCC;

    @Column(name = "bike_type", length = 30)
    private String bikeType; // Sports, Cruiser, Touring, etc.

    @Column(name = "has_abs")
    private Boolean hasABS;

    @Column(name = "gear_count")
    private Integer gearCount;

    public Bike(String brand, String model, Integer year, String color,
                Integer engineCC, String bikeType, Boolean hasABS, Integer gearCount) {
        super(brand, model, year, color);
        this.engineCC = engineCC;
        this.bikeType = bikeType;
        this.hasABS = hasABS;
        this.gearCount = gearCount;
    }
}
