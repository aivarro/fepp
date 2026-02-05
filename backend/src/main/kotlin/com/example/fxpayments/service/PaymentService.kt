package com.example.fxpayments.service

import com.example.fxpayments.domain.PaymentEntity
import com.example.fxpayments.dto.CreatePaymentRequest
import com.example.fxpayments.dto.PaymentResponse
import com.example.fxpayments.exception.FeeCalculationException
import com.example.fxpayments.exception.PaymentNotFoundException
import com.example.fxpayments.exception.PaymentValidationException
import com.example.fxpayments.repository.PaymentRepository
import org.slf4j.LoggerFactory
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * Service layer for payment operations.
 * Handles business logic, validation, and transaction management.
 */
@Service
@Transactional(readOnly = true)
class PaymentService(
    private val repository: PaymentRepository,
    private val feeCalculator: FeeCalculator
) {
    private val logger = LoggerFactory.getLogger(javaClass)
    
    /**
     * Create a new payment with fee calculation
     * @throws PaymentValidationException if validation fails
     * @throws FeeCalculationException if fee calculation fails
     */
    @Transactional
    fun create(request: CreatePaymentRequest): PaymentResponse {
        logger.info("Creating payment for recipient: {}, amount: {} {}", 
            request.recipient, request.amount, request.currency)
        
        try {
            validatePaymentRequest(request)
            
            val fee = feeCalculator.calculate(request.amount, request.currency)
            
            val entity = PaymentEntity(
                recipient = request.recipient,
                iban = request.iban.replace(" ", "").uppercase(),
                amount = request.amount,
                currency = request.currency,
                fee = fee
            )
            
            val savedEntity = repository.save(entity)
            logger.info("Payment created successfully with id: {}", savedEntity.id)
            
            return PaymentResponse.from(savedEntity)
            
        } catch (e: IllegalArgumentException) {
            logger.error("Payment creation failed: {}", e.message)
            throw FeeCalculationException("Failed to calculate fee: ${e.message}", e)
        } catch (e: Exception) {
            logger.error("Unexpected error creating payment", e)
            throw e
        }
    }
    
    /**
     * Get payment by ID
     * @throws PaymentNotFoundException if payment doesn't exist
     */
    fun getById(id: Long): PaymentResponse {
        logger.debug("Fetching payment with id: {}", id)
        
        val entity = repository.findByIdOrNull(id)
            ?: throw PaymentNotFoundException(id)
        
        return PaymentResponse.from(entity)
    }
    
    /**
     * Get all payments ordered by creation date (newest first)
     */
    fun getAll(): List<PaymentResponse> {
        logger.debug("Fetching all payments")
        
        return repository.findAllByOrderByCreatedAtDesc()
            .map { PaymentResponse.from(it) }
    }
    
    /**
     * Validate payment request business rules
     */
    private fun validatePaymentRequest(request: CreatePaymentRequest) {
        // Additional business validation beyond bean validation
        if (request.amount.scale() > 4) {
            throw PaymentValidationException("Amount cannot have more than 4 decimal places")
        }
        
        // Validate IBAN country code matches expected format
        val countryCode = request.iban.take(2).uppercase()
        if (!countryCode.matches(Regex("[A-Z]{2}"))) {
            throw PaymentValidationException("Invalid IBAN country code")
        }
    }
}