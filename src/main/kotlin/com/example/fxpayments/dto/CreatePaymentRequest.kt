package com.example.fxpayments.dto

import com.example.fxpayments.domain.Currency
import com.example.fxpayments.validation.ValidIban
import jakarta.validation.constraints.*
import java.math.BigDecimal

/**
 * Request DTO for creating a new payment.
 * Contains comprehensive validation rules.
 */
data class CreatePaymentRequest(
    @field:NotBlank(message = "Recipient name is required")
    @field:Size(min = 2, max = 255, message = "Recipient name must be between 2 and 255 characters")
    val recipient: String,
    
    @field:NotBlank(message = "IBAN is required")
    @field:ValidIban
    val iban: String,
    
    @field:NotNull(message = "Amount is required")
    @field:DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @field:DecimalMax(value = "1000000.00", message = "Amount cannot exceed 1,000,000")
    @field:Digits(integer = 15, fraction = 4, message = "Amount format is invalid")
    val amount: BigDecimal,
    
    @field:NotNull(message = "Currency is required")
    val currency: Currency,
    
    @field:Size(max = 500, message = "Description cannot exceed 500 characters")
    val description: String? = null
)