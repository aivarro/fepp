package com.example.fxpayments.controller

import com.example.fxpayments.dto.CreatePaymentRequest
import com.example.fxpayments.dto.PaymentResponse
import com.example.fxpayments.service.PaymentService
import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

/**
 * REST controller for payment operations.
 * Provides endpoints for creating and retrieving payments.
 */
@RestController
@RequestMapping("/api/v1/payments")
@CrossOrigin(origins = ["http://localhost:5173", "http://localhost:3000"])
class PaymentController(
    private val service: PaymentService
) {
    private val logger = LoggerFactory.getLogger(javaClass)
    
    /**
     * Create a new payment
     * 
     * @param request Payment creation request with validation
     * @return Created payment with HTTP 201 status
     */
    @PostMapping
    fun createPayment(
        @Valid @RequestBody request: CreatePaymentRequest
    ): ResponseEntity<PaymentResponse> {
        logger.info("Received payment creation request for recipient: {}", request.recipient)
        
        val payment = service.create(request)
        
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(payment)
    }
    
    /**
     * Get payment by ID
     * 
     * @param id Payment identifier
     * @return Payment details or 404 if not found
     */
    @GetMapping("/{id}")
    fun getPaymentById(
        @PathVariable id: Long
    ): ResponseEntity<PaymentResponse> {
        logger.debug("Fetching payment with id: {}", id)
        
        val payment = service.getById(id)
        
        return ResponseEntity.ok(payment)
    }
    
    /**
     * Get payment history (all payments)
     * 
     * @return List of all payments ordered by creation date (newest first)
     */
    @GetMapping
    fun getPaymentHistory(): ResponseEntity<List<PaymentResponse>> {
        logger.debug("Fetching payment history")
        
        val payments = service.getAll()
        
        return ResponseEntity.ok(payments)
    }
    
    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    fun health(): ResponseEntity<Map<String, String>> {
        return ResponseEntity.ok(mapOf(
            "status" to "UP",
            "service" to "Payment Service"
        ))
    }
}