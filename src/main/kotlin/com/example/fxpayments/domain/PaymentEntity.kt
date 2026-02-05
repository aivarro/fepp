package com.example.fxpayments.domain

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.Instant

/**
 * Represents a payment transaction in the system.
 * This entity is immutable to ensure data integrity.
 */
@Entity
@Table(name = "payments", indexes = [
    Index(name = "idx_created_at", columnList = "createdAt"),
    Index(name = "idx_currency", columnList = "currency")
])
data class PaymentEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    
    @Column(nullable = false, length = 255)
    val recipient: String,
    
    @Column(nullable = false, length = 34) // Max IBAN length
    val iban: String,
    
    @Column(nullable = false, precision = 19, scale = 4)
    val amount: BigDecimal,
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    val currency: Currency,
    
    @Column(nullable = false, precision = 19, scale = 4)
    val fee: BigDecimal,
    
    @Column(nullable = false)
    val createdAt: Instant = Instant.now()
) {
    init {
        require(recipient.isNotBlank()) { "Recipient cannot be blank" }
        require(iban.isNotBlank()) { "IBAN cannot be blank" }
        require(amount > BigDecimal.ZERO) { "Amount must be positive" }
        require(fee >= BigDecimal.ZERO) { "Fee cannot be negative" }
    }
    
    /**
     * Calculates the total amount including fee
     */
    fun totalAmount(): BigDecimal = amount + fee
}