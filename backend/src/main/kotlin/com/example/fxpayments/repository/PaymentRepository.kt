package com.example.fxpayments.repository

import com.example.fxpayments.domain.PaymentEntity
import org.springframework.data.jpa.repository.JpaRepository

interface PaymentRepository : JpaRepository<PaymentEntity, Long> {
    fun findAllByOrderByCreatedAtDesc(): List<PaymentEntity>
}