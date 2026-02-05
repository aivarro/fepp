package com.example.fxpayments.domain
import com.fasterxml.jackson.annotation.JsonValue

enum class Currency(
    @JsonValue val code: String,
    val symbol: String,
    val label: String
) {
    EUR("EUR", "€", "Euro"),
    USD("USD", "$", "US Dollar"),
    GBP("GBP", "£", "British Pound");

    companion object {
        fun fromCode(code: String): Currency? {
            return values().find { it.code == code }
        }
    }
}