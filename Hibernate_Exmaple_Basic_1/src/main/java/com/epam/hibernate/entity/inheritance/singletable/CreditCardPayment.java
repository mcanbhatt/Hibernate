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
 * Credit Card Payment - SINGLE_TABLE subclass
 *
 * @DiscriminatorValue: When this entity is persisted, "CREDIT_CARD" is stored in payment_type column
 */
@Entity
@DiscriminatorValue("CREDIT_CARD")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class CreditCardPayment extends PaymentSingleTable {

    @Column(name = "card_number", length = 20)
    private String cardNumber;

    @Column(name = "card_holder_name", length = 100)
    private String cardHolderName;

    @Column(length = 4)
    private String cvv;

    @Column(name = "expiry_month")
    private Integer expiryMonth;

    @Column(name = "expiry_year")
    private Integer expiryYear;

    public CreditCardPayment(Double amount, LocalDateTime paymentDate, String description,
                            String cardNumber, String cardHolderName, String cvv,
                            Integer expiryMonth, Integer expiryYear) {
        super(amount, paymentDate, description);
        this.cardNumber = cardNumber;
        this.cardHolderName = cardHolderName;
        this.cvv = cvv;
        this.expiryMonth = expiryMonth;
        this.expiryYear = expiryYear;
    }
}
