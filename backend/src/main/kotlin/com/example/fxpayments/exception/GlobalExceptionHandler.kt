package com.example.fxpayments.exception

import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.validation.FieldError
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.context.request.WebRequest
import java.time.Instant

/**
 * Global exception handler for REST controllers
 */
@RestControllerAdvice
class GlobalExceptionHandler {
    
    private val logger = LoggerFactory.getLogger(javaClass)
    
    /**
     * Handle validation errors from @Valid annotations
     */
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidationExceptions(
        ex: MethodArgumentNotValidException,
        request: WebRequest
    ): ResponseEntity<ErrorResponse> {
        val errors = ex.bindingResult.allErrors.associate { error ->
            val key = when (error) {
                is FieldError -> error.field
                else -> error.objectName
            }
            val errorMessage = error.defaultMessage ?: "Validation failed"
            key to errorMessage
        }

        logger.warn("Validation failed: {}", errors)

        val errorResponse = ErrorResponse(
            timestamp = Instant.now(),
            status = HttpStatus.BAD_REQUEST.value(),
            error = "Validation Failed",
            message = "Invalid request parameters",
            path = request.getDescription(false).removePrefix("uri="),
            details = errors
        )

        return ResponseEntity.badRequest().body(errorResponse)
    }
    /**
     * Handle payment not found errors
     */
    @ExceptionHandler(PaymentNotFoundException::class)
    fun handlePaymentNotFoundException(
        ex: PaymentNotFoundException,
        request: WebRequest
    ): ResponseEntity<ErrorResponse> {
        logger.warn("Payment not found: {}", ex.message)
        
        val errorResponse = ErrorResponse(
            timestamp = Instant.now(),
            status = HttpStatus.NOT_FOUND.value(),
            error = "Not Found",
            message = ex.message ?: "Payment not found",
            path = request.getDescription(false).removePrefix("uri=")
        )
        
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse)
    }
    
    /**
     * Handle payment validation errors
     */
    @ExceptionHandler(PaymentValidationException::class)
    fun handlePaymentValidationException(
        ex: PaymentValidationException,
        request: WebRequest
    ): ResponseEntity<ErrorResponse> {
        logger.warn("Payment validation failed: {}", ex.message)
        
        val errorResponse = ErrorResponse(
            timestamp = Instant.now(),
            status = HttpStatus.BAD_REQUEST.value(),
            error = "Validation Error",
            message = ex.message ?: "Payment validation failed",
            path = request.getDescription(false).removePrefix("uri=")
        )
        
        return ResponseEntity.badRequest().body(errorResponse)
    }
    
    /**
     * Handle fee calculation errors
     */
    @ExceptionHandler(FeeCalculationException::class)
    fun handleFeeCalculationException(
        ex: FeeCalculationException,
        request: WebRequest
    ): ResponseEntity<ErrorResponse> {
        logger.error("Fee calculation failed: {}", ex.message)
        
        val errorResponse = ErrorResponse(
            timestamp = Instant.now(),
            status = HttpStatus.UNPROCESSABLE_ENTITY.value(),
            error = "Fee Calculation Error",
            message = ex.message ?: "Failed to calculate fee",
            path = request.getDescription(false).removePrefix("uri=")
        )
        
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(errorResponse)
    }
    
    /**
     * Handle unsupported currency errors
     */
    @ExceptionHandler(UnsupportedCurrencyException::class)
    fun handleUnsupportedCurrencyException(
        ex: UnsupportedCurrencyException,
        request: WebRequest
    ): ResponseEntity<ErrorResponse> {
        logger.warn("Unsupported currency: {}", ex.message)
        
        val errorResponse = ErrorResponse(
            timestamp = Instant.now(),
            status = HttpStatus.BAD_REQUEST.value(),
            error = "Unsupported Currency",
            message = ex.message ?: "Currency not supported",
            path = request.getDescription(false).removePrefix("uri=")
        )
        
        return ResponseEntity.badRequest().body(errorResponse)
    }
    
    /**
     * Handle all other unexpected exceptions
     */
    @ExceptionHandler(Exception::class)
    fun handleGlobalException(
        ex: Exception,
        request: WebRequest
    ): ResponseEntity<ErrorResponse> {
        logger.error("Unexpected error occurred", ex)
        
        val errorResponse = ErrorResponse(
            timestamp = Instant.now(),
            status = HttpStatus.INTERNAL_SERVER_ERROR.value(),
            error = "Internal Server Error",
            message = "An unexpected error occurred. Please try again later.",
            path = request.getDescription(false).removePrefix("uri=")
        )
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse)
    }
}

/**
 * Standardized error response structure
 */
data class ErrorResponse(
    val timestamp: Instant,
    val status: Int,
    val error: String,
    val message: String,
    val path: String,
    val details: Map<String, String>? = null
)
