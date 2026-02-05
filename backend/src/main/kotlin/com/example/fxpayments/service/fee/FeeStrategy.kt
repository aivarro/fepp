package com.example.fxpayments.service.fee

import com.example.fxpayments.domain.Currency
import java.math.BigDecimal

/**
 * Strategy interface for fee calculation.
 * Allows different fee calculation strategies per currency.
 */
interface FeeStrategy {
    /**
     * Calculate fee for given amount
     */
    fun calculateFee(amount: BigDecimal): BigDecimal
    
    /**
     * The currency this strategy applies to
     */
    val currency: Currency
}

/**
 * Zero fee strategy (e.g., for EUR)
 */
class ZeroFeeStrategy(override val currency: Currency) : FeeStrategy {
    override fun calculateFee(amount: BigDecimal): BigDecimal = BigDecimal.ZERO
}

/**
 * Percentage-based fee strategy with minimum fee
 */
class PercentageWithMinimumFeeStrategy(
    override val currency: Currency,
    private val percentage: BigDecimal,
    private val minimumFee: BigDecimal
) : FeeStrategy {
    
    init {
        require(percentage >= BigDecimal.ZERO) { "Percentage cannot be negative" }
        require(percentage <= BigDecimal.ONE) { "Percentage cannot exceed 100%" }
        require(minimumFee >= BigDecimal.ZERO) { "Minimum fee cannot be negative" }
    }
    
    override fun calculateFee(amount: BigDecimal): BigDecimal {
        val calculatedFee = amount.multiply(percentage)
        return calculatedFee.max(minimumFee)
    }
}

/**
 * Fixed fee strategy
 */
class FixedFeeStrategy(
    override val currency: Currency,
    private val fixedAmount: BigDecimal
) : FeeStrategy {
    
    init {
        require(fixedAmount >= BigDecimal.ZERO) { "Fixed fee cannot be negative" }
    }
    
    override fun calculateFee(amount: BigDecimal): BigDecimal = fixedAmount
}
