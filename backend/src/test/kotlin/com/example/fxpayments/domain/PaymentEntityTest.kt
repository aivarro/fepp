package com.example.fxpayments.domain

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.math.BigDecimal

class PaymentEntityTest {

    @Test
    fun `should create valid payment entity`() {
        val payment = PaymentEntity(
            id = 1L,
            recipient = "John Doe",
            iban = "GB82WEST12345698765432",
            amount = BigDecimal("100.00"),
            currency = Currency.USD,
            fee = BigDecimal("5.00")
        )

        assertNotNull(payment)
        assertEquals(1L, payment.id)
        assertEquals("John Doe", payment.recipient)
        assertEquals(BigDecimal("100.00"), payment.amount)
    }

    @Test
    fun `should calculate total amount correctly`() {
        val payment = PaymentEntity(
            recipient = "John Doe",
            iban = "GB82WEST12345698765432",
            amount = BigDecimal("100.00"),
            currency = Currency.USD,
            fee = BigDecimal("5.00")
        )

        assertEquals(BigDecimal("105.00"), payment.totalAmount())
    }

    @Test
    fun `should throw exception for blank recipient`() {
        val exception = assertThrows<IllegalArgumentException> {
            PaymentEntity(
                recipient = "",
                iban = "GB82WEST12345698765432",
                amount = BigDecimal("100.00"),
                currency = Currency.USD,
                fee = BigDecimal("5.00")
            )
        }
        assertEquals("Recipient cannot be blank", exception.message)
    }

    @Test
    fun `should throw exception for blank IBAN`() {
        val exception = assertThrows<IllegalArgumentException> {
            PaymentEntity(
                recipient = "John Doe",
                iban = "",
                amount = BigDecimal("100.00"),
                currency = Currency.USD,
                fee = BigDecimal("5.00")
            )
        }
        assertEquals("IBAN cannot be blank", exception.message)
    }

    @Test
    fun `should throw exception for non-positive amount`() {
        val exception = assertThrows<IllegalArgumentException> {
            PaymentEntity(
                recipient = "John Doe",
                iban = "GB82WEST12345698765432",
                amount = BigDecimal.ZERO,
                currency = Currency.USD,
                fee = BigDecimal("5.00")
            )
        }
        assertEquals("Amount must be positive", exception.message)
    }

    @Test
    fun `should throw exception for negative fee`() {
        val exception = assertThrows<IllegalArgumentException> {
            PaymentEntity(
                recipient = "John Doe",
                iban = "GB82WEST12345698765432",
                amount = BigDecimal("100.00"),
                currency = Currency.USD,
                fee = BigDecimal("-5.00")
            )
        }
        assertEquals("Fee cannot be negative", exception.message)
    }
}
