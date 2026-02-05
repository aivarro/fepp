package com.example.fxpayments.service

import com.example.fxpayments.domain.Currency
import com.example.fxpayments.service.fee.FeeStrategy
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.math.BigDecimal

/**
 * Service for calculating payment fees using strategy pattern.
 * Delegates calculation to currency-specific strategies.
 */
@Component
class FeeCalculator(
    private val feeStrategies: Map<Currency, FeeStrategy>
) {
    private val logger = LoggerFactory.getLogger(javaClass)
    
    /**
     * Calculate fee for given amount and currency
     * @throws IllegalArgumentException if currency is not supported
     */
    fun calculate(amount: BigDecimal, currency: Currency): BigDecimal {
        require(amount >= BigDecimal.ZERO) { "Amount cannot be negative" }
        
        val strategy = feeStrategies[currency]
            ?: throw IllegalArgumentException("No fee strategy configured for currency: $currency")
        
        val fee = strategy.calculateFee(amount)
        logger.debug("Calculated fee for {} {}: {} {}", amount, currency, fee, currency)
        
        return fee
    }
    
    /**
     * Get all supported currencies
     */
    fun supportedCurrencies(): Set<Currency> = feeStrategies.keys
}