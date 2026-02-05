package com.example.fxpayments.service

import com.example.fxpayments.config.FeeConfiguration
import com.example.fxpayments.domain.Currency
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.math.BigDecimal

class FeeCalculatorTest {

    private val feeConfig = FeeConfiguration()
    private val calculator = FeeCalculator(feeConfig.feeStrategies())

    @Test
    fun `should calculate minimum fee for 100 USD`() {
        val fee = calculator.calculate(BigDecimal("100.00"), Currency.USD)
        assertEquals(BigDecimal("5.00"), fee)
    }

    @Test
    fun `should calculate 1 percent fee for 1000 USD`() {
        val fee = calculator.calculate(BigDecimal("1000.00"), Currency.USD)
        assertEquals(BigDecimal("10.0000"), fee)
    }

    @Test
    fun `should calculate zero fee for EUR`() {
        val fee = calculator.calculate(BigDecimal("500.00"), Currency.EUR)
        assertEquals(BigDecimal.ZERO, fee)
    }
    
    @Test
    fun `should calculate minimum fee for 100 GBP`() {
        val fee = calculator.calculate(BigDecimal("100.00"), Currency.GBP)
        assertEquals(BigDecimal("5.00"), fee)
    }
    
    @Test
    fun `should calculate 1 percent fee for 2000 GBP`() {
        val fee = calculator.calculate(BigDecimal("2000.00"), Currency.GBP)
        assertEquals(BigDecimal("20.0000"), fee)
    }
    
    @Test
    fun `should throw exception for negative amount`() {
        val exception = assertThrows<IllegalArgumentException> {
            calculator.calculate(BigDecimal("-100.00"), Currency.USD)
        }
        assertEquals("Amount cannot be negative", exception.message)
    }
    
    @Test
    fun `should calculate fee for zero amount`() {
        val fee = calculator.calculate(BigDecimal.ZERO, Currency.USD)
        assertEquals(BigDecimal("5.00"), fee) // Minimum fee applies
    }
    
    @Test
    fun `should handle large amounts correctly`() {
        val fee = calculator.calculate(BigDecimal("100000.00"), Currency.USD)
        assertEquals(BigDecimal("1000.0000"), fee)
    }
    
    @Test
    fun `should return all supported currencies`() {
        val currencies = calculator.supportedCurrencies()
        assertEquals(setOf(Currency.EUR, Currency.USD, Currency.GBP), currencies)
    }
}