package com.epam.hibernate.entity.inheritance.tableperclass;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Electronics - TABLE_PER_CLASS subclass
 *
 * This will create an ELECTRONICS table with ALL fields (including parent fields)
 */
@Entity
@Table(name = "electronics")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class Electronics extends ProductTablePerClass {

    @Column(length = 50)
    private String brand;

    @Column(name = "warranty_months")
    private Integer warrantyMonths;

    @Column(name = "model_number", length = 100)
    private String modelNumber;

    @Column(length = 50)
    private String category; // Laptop, Phone, TV, etc.

    public Electronics(String name, Double price, LocalDate releaseDate, String description,
                      String brand, Integer warrantyMonths, String modelNumber, String category) {
        super(name, price, releaseDate, description);
        this.brand = brand;
        this.warrantyMonths = warrantyMonths;
        this.modelNumber = modelNumber;
        this.category = category;
    }
}
