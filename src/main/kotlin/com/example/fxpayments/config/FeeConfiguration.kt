package com.example.fxpayments.config

import com.example.fxpayments.domain.Currency
import com.example.fxpayments.service.fee.*
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.math.BigDecimal

/**
 * Configuration for fee calculation strategies
 */
@Configuration
class FeeConfiguration {
    
    /**
     * Define fee strategies for each currency
     */
    @Bean
    fun feeStrategies(): Map<Currency, FeeStrategy> = mapOf(
        Currency.EUR to ZeroFeeStrategy(Currency.EUR),
        Currency.USD to PercentageWithMinimumFeeStrategy(
            currency = Currency.USD,
            percentage = BigDecimal("0.01"), // 1%
            minimumFee = BigDecimal("5.00")
        ),
        Currency.GBP to PercentageWithMinimumFeeStrategy(
            currency = Currency.GBP,
            percentage = BigDecimal("0.01"), // 1%
            minimumFee = BigDecimal("5.00")
        )
    )
}
