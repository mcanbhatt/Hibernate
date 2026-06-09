package com.epam.hibernate.entity.inheritance.singletable;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * SINGLE_TABLE Inheritance Strategy
 *
 * All classes in the hierarchy are stored in ONE table
 *
 * Table Structure:
 * ┌────┬───────┬────────┬──────────────┬──────────────┬────────────────┐
 * │ ID │ DTYPE │ AMOUNT │ CARD_NUMBER  │ CVV          │ CURRENCY       │
 * ├────┼───────┼────────┼──────────────┼──────────────┼────────────────┤
 * │ 1  │ CC    │ 100.00 │ 1234-5678-.. │ 123          │ NULL           │
 * │ 2  │ CASH  │ 50.00  │ NULL         │ NULL         │ USD            │
 * └────┴───────┴────────┴──────────────┴──────────────┴────────────────┘
 *
 * Pros:
 * - Best performance (no joins)
 * - Polymorphic queries are fast
 * - Simple structure
 *
 * Cons:
 * - NOT NULL constraints difficult (all subclass columns must be nullable)
 * - Table can become very wide with many subclasses
 * - Data integrity concerns
 *
 * @DiscriminatorColumn: Specifies the column to identify subclass type
 * @DiscriminatorValue: Value for this specific subclass
 */
@Entity
@Table(name = "payment_single_table")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(
    name = "payment_type",
    discriminatorType = DiscriminatorType.STRING
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public abstract class PaymentSingleTable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Double amount;

    @Column(name = "payment_date")
    private LocalDateTime paymentDate;

    @Column(length = 255)
    private String description;

    public PaymentSingleTable(Double amount, LocalDateTime paymentDate, String description) {
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.description = description;
    }
}
