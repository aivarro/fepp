package com.example.fxpayments.service

import com.example.fxpayments.domain.Currency
import com.example.fxpayments.domain.PaymentEntity
import com.example.fxpayments.dto.CreatePaymentRequest
import com.example.fxpayments.exception.FeeCalculationException
import com.example.fxpayments.exception.PaymentNotFoundException
import com.example.fxpayments.exception.PaymentValidationException
import com.example.fxpayments.repository.PaymentRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.kotlin.*
import java.math.BigDecimal

class PaymentServiceTest {

    private lateinit var paymentRepository: PaymentRepository
    private lateinit var feeCalculator: FeeCalculator
    private lateinit var paymentService: PaymentService

    @BeforeEach
    fun setup() {
        paymentRepository = mock()
        feeCalculator = mock()
        paymentService = PaymentService(paymentRepository, feeCalculator)
    }

    @Test
    fun `should create payment successfully`() {
        // Given
        val request = CreatePaymentRequest(
            recipient = "John Doe",
            iban = "GB82 WEST 1234 5698 7654 32",
            amount = BigDecimal("100.00"),
            currency = Currency.USD
        )
        val fee = BigDecimal("5.00")
        val savedEntity = PaymentEntity(
            id = 1L,
            recipient = "John Doe",
            iban = "GB82WEST12345698765432",
            amount = BigDecimal("100.00"),
            currency = Currency.USD,
            fee = fee
        )

        whenever(feeCalculator.calculate(any(), any())).thenReturn(fee)
        whenever(paymentRepository.save(any<PaymentEntity>())).thenReturn(savedEntity)

        // When
        val result = paymentService.create(request)

        // Then
        assertNotNull(result)
        assertEquals(1L, result.id)
        assertEquals("John Doe", result.recipient)
        assertEquals(BigDecimal("100.00"), result.amount)
        assertEquals(Currency.USD, result.currency)
        assertEquals(BigDecimal("5.00"), result.fee)
        
        verify(feeCalculator).calculate(BigDecimal("100.00"), Currency.USD)
        verify(paymentRepository).save(any())
    }

    @Test
    fun `should throw exception when amount has more than 4 decimal places`() {
        // Given
        val request = CreatePaymentRequest(
            recipient = "John Doe",
            iban = "GB82WEST12345698765432",
            amount = BigDecimal("100.12345"),
            currency = Currency.USD
        )

        // When & Then
        val exception = assertThrows<PaymentValidationException> {
            paymentService.create(request)
        }
        assertEquals("Amount cannot have more than 4 decimal places", exception.message)
    }

    @Test
    fun `should throw exception when fee calculation fails`() {
        // Given
        val request = CreatePaymentRequest(
            recipient = "John Doe",
            iban = "GB82WEST12345698765432",
            amount = BigDecimal("100.00"),
            currency = Currency.USD
        )

        whenever(feeCalculator.calculate(any(), any()))
            .thenThrow(IllegalArgumentException("Invalid currency"))

        // When & Then
        val exception = assertThrows<FeeCalculationException> {
            paymentService.create(request)
        }
        assertTrue(exception.message!!.contains("Failed to calculate fee"))
    }

    @Test
    fun `should get payment by id successfully`() {
        // Given
        val entity = PaymentEntity(
            id = 1L,
            recipient = "John Doe",
            iban = "GB82WEST12345698765432",
            amount = BigDecimal("100.00"),
            currency = Currency.USD,
            fee = BigDecimal("5.00")
        )

        whenever(paymentRepository.findById(1L)).thenReturn(java.util.Optional.of(entity))

        // When
        val result = paymentService.getById(1L)

        // Then
        assertNotNull(result)
        assertEquals(1L, result.id)
        assertEquals("John Doe", result.recipient)
    }

    @Test
    fun `should throw exception when payment not found`() {
        // Given
        whenever(paymentRepository.findById(999L)).thenReturn(java.util.Optional.empty())

        // When & Then
        val exception = assertThrows<PaymentNotFoundException> {
            paymentService.getById(999L)
        }
        assertEquals("Payment not found with id: 999", exception.message)
    }

    @Test
    fun `should get all payments ordered by date`() {
        // Given
        val entities = listOf(
            PaymentEntity(
                id = 1L,
                recipient = "John Doe",
                iban = "GB82WEST12345698765432",
                amount = BigDecimal("100.00"),
                currency = Currency.USD,
                fee = BigDecimal("5.00")
            ),
            PaymentEntity(
                id = 2L,
                recipient = "Jane Smith",
                iban = "GB82WEST12345698765433",
                amount = BigDecimal("200.00"),
                currency = Currency.EUR,
                fee = BigDecimal.ZERO
            )
        )

        whenever(paymentRepository.findAllByOrderByCreatedAtDesc()).thenReturn(entities)

        // When
        val results = paymentService.getAll()

        // Then
        assertEquals(2, results.size)
        assertEquals("John Doe", results[0].recipient)
        assertEquals("Jane Smith", results[1].recipient)
    }

    @Test
    fun `should normalize IBAN to uppercase without spaces`() {
        // Given
        val request = CreatePaymentRequest(
            recipient = "John Doe",
            iban = "gb82 west 1234 5698 7654 32",
            amount = BigDecimal("100.00"),
            currency = Currency.USD
        )
        val fee = BigDecimal("5.00")

        whenever(feeCalculator.calculate(any(), any())).thenReturn(fee)
        whenever(paymentRepository.save(any<PaymentEntity>())).thenAnswer { invocation ->
            val entity = invocation.getArgument<PaymentEntity>(0)
            entity.copy(id = 1L)
        }

        // When
        paymentService.create(request)

        // Then
        verify(paymentRepository).save(argThat { 
            iban == "GB82WEST12345698765432"
        })
    }
}
