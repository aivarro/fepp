package com.example.fxpayments.exception

/**
 * Base exception for payment-related business logic errors
 */
sealed class PaymentException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)

/**
 * Thrown when payment validation fails
 */
class PaymentValidationException(message: String) : PaymentException(message)

/**
 * Thrown when requested payment is not found
 */
class PaymentNotFoundException(id: Long) : PaymentException("Payment not found with id: $id")

/**
 * Thrown when fee calculation fails
 */
class FeeCalculationException(message: String, cause: Throwable? = null) : PaymentException(message, cause)

/**
 * Thrown when currency is not supported
 */
class UnsupportedCurrencyException(currency: String) : PaymentException("Currency not supported: $currency")
