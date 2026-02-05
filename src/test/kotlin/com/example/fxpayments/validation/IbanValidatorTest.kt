package com.example.fxpayments.validation

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class IbanValidatorTest {

    private lateinit var validator: IbanValidator

    @BeforeEach
    fun setup() {
        validator = IbanValidator()
    }

    @Test
    fun `should validate correct IBAN`() {
        val validIbans = listOf(
            "GB82WEST12345698765432",
            "DE89370400440532013000",
            "FR1420041010050500013M02606",
            "IT60X0542811101000000123456"
        )

        validIbans.forEach { iban ->
            assertTrue(validator.isValid(iban, mock()), "IBAN $iban should be valid")
        }
    }

    @Test
    fun `should reject invalid IBAN format`() {
        val invalidIbans = listOf(
            "GB82WEST",           // Too short
            "1234567890123456",   // Doesn't start with letters
            "GB123456789012345678901234567890123", // Too long
            "",                   // Empty
            "   "                 // Blank
        )

        invalidIbans.forEach { iban ->
            assertFalse(validator.isValid(iban, mock()), "IBAN $iban should be invalid")
        }
    }

    @Test
    fun `should handle null IBAN`() {
        assertFalse(validator.isValid(null, mock()))
    }

    @Test
    fun `should accept IBAN with spaces and convert to uppercase`() {
        val iban = "gb82 west 1234 5698 7654 32"
        assertTrue(validator.isValid(iban, mock()))
    }

    private fun mock(): jakarta.validation.ConstraintValidatorContext {
        return org.mockito.kotlin.mock()
    }
}
