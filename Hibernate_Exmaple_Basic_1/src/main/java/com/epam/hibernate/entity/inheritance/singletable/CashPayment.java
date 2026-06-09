package com.epam.hibernate.entity.inheritance.singletable;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Cash Payment - SINGLE_TABLE subclass
 *
 * @DiscriminatorValue: When this entity is persisted, "CASH" is stored in payment_type column
 */
@Entity
@DiscriminatorValue("CASH")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class CashPayment extends PaymentSingleTable {

    @Column(length = 10)
    private String currency;

    @Column(name = "received_by", length = 100)
    private String receivedBy;

    @Column(name = "receipt_number", length = 50)
    private String receiptNumber;

    public CashPayment(Double amount, LocalDateTime paymentDate, String description,
                       String currency, String receivedBy, String receiptNumber) {
        super(amount, paymentDate, description);
        this.currency = currency;
        this.receivedBy = receivedBy;
        this.receiptNumber = receiptNumber;
    }
}
