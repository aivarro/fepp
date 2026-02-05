package com.example.fxpayments.domain

/**
 * Supported currencies for payment transactions.
 * Each currency has associated metadata for display and processing.
 */
enum class Currency(val displayName: String, val symbol: String) {
    EUR("Euro", "€"),
    USD("US Dollar", "$"),
    GBP("British Pound", "£");
    
    companion object {
        /**
         * Safely parse currency from string, returning null if invalid
         */
        fun fromStringOrNull(value: String?): Currency? =
            value?.let { values().find { it.name.equals(value, ignoreCase = true) } }
    }
}