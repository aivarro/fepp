package com.example.fxpayments.dto

import com.example.fxpayments.domain.Currency
import com.example.fxpayments.domain.PaymentEntity
import java.math.BigDecimal
import java.time.Instant

/**
 * Response DTO for payment operations.
 * Separates internal entity representation from API response.
 */
data class PaymentResponse(
    val id: Long,
    val recipient: String,
    val iban: String,
    val amount: BigDecimal,
    val currency: Currency,
    val fee: BigDecimal,
    val totalAmount: BigDecimal,
    val createdAt: Instant
) {
    companion object {
        /**
         * Factory method to create response from entity
         */
        fun from(entity: PaymentEntity): PaymentResponse =
            PaymentResponse(
                id = entity.id,
                recipient = entity.recipient,
                iban = maskIban(entity.iban),
                amount = entity.amount,
                currency = entity.currency,
                fee = entity.fee,
                totalAmount = entity.totalAmount(),
                createdAt = entity.createdAt
            )
        
        /**
         * Mask IBAN for security (show only last 4 characters)
         */
        private fun maskIban(iban: String): String {
            if (iban.length <= 4) return iban
            return "*".repeat(iban.length - 4) + iban.takeLast(4)
        }
    }
}
