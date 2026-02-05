package com.example.fxpayments.controller

import com.example.fxpayments.domain.Currency
import com.example.fxpayments.dto.CreatePaymentRequest
import com.example.fxpayments.dto.PaymentResponse
import com.example.fxpayments.exception.PaymentNotFoundException
import com.example.fxpayments.service.PaymentService
import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import java.math.BigDecimal
import java.time.Instant

@WebMvcTest(PaymentController::class)
@AutoConfigureMockMvc(addFilters = false)
class PaymentControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @MockBean
    private lateinit var paymentService: PaymentService

    @Test
    fun `should create payment and return 201`() {
        // Given
        val request = CreatePaymentRequest(
            recipient = "John Doe",
            iban = "GB82WEST12345698765432",
            amount = BigDecimal("100.00"),
            currency = Currency.USD
        )
        
        val response = PaymentResponse(
            id = 1L,
            recipient = "John Doe",
            iban = "****5432",
            amount = BigDecimal("100.00"),
            currency = Currency.USD,
            fee = BigDecimal("5.00"),
            totalAmount = BigDecimal("105.00"),
            createdAt = Instant.now()
        )

        whenever(paymentService.create(any())).thenReturn(response)

        // When & Then
        mockMvc.perform(
            post("/api/v1/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.recipient").value("John Doe"))
            .andExpect(jsonPath("$.amount").value(100.00))
            .andExpect(jsonPath("$.fee").value(5.00))
    }

    @Test
    fun `should return 400 when validation fails`() {
        // Given
        val invalidRequest = CreatePaymentRequest(
            recipient = "",
            iban = "",
            amount = BigDecimal("-10.00"),
            currency = Currency.USD
        )

        // When & Then
        mockMvc.perform(
            post("/api/v1/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest))
        )
            .andExpect(status().isBadRequest)
    }

    @Test
    fun `should get payment by id and return 200`() {
        // Given
        val response = PaymentResponse(
            id = 1L,
            recipient = "John Doe",
            iban = "****5432",
            amount = BigDecimal("100.00"),
            currency = Currency.USD,
            fee = BigDecimal("5.00"),
            totalAmount = BigDecimal("105.00"),
            createdAt = Instant.now()
        )

        whenever(paymentService.getById(1L)).thenReturn(response)

        // When & Then
        mockMvc.perform(get("/api/v1/payments/1"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.recipient").value("John Doe"))
    }

    @Test
    fun `should return 404 when payment not found`() {
        // Given
        whenever(paymentService.getById(999L))
            .thenThrow(PaymentNotFoundException(999L))

        // When & Then
        mockMvc.perform(get("/api/v1/payments/999"))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `should get all payments and return 200`() {
        // Given
        val responses = listOf(
            PaymentResponse(
                id = 1L,
                recipient = "John Doe",
                iban = "****5432",
                amount = BigDecimal("100.00"),
                currency = Currency.USD,
                fee = BigDecimal("5.00"),
                totalAmount = BigDecimal("105.00"),
                createdAt = Instant.now()
            )
        )

        whenever(paymentService.getAll()).thenReturn(responses)

        // When & Then
        mockMvc.perform(get("/api/v1/payments"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].recipient").value("John Doe"))
    }

    @Test
    fun `should return health status`() {
        // When & Then
        mockMvc.perform(get("/api/v1/payments/health"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("UP"))
            .andExpect(jsonPath("$.service").value("Payment Service"))
    }
}
