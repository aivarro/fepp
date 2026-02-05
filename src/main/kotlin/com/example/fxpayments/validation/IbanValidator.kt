package com.example.fxpayments.validation

import jakarta.validation.Constraint
import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext
import jakarta.validation.Payload
import kotlin.reflect.KClass

/**
 * Custom annotation for IBAN validation
 */
@Target(AnnotationTarget.FIELD, AnnotationTarget.PROPERTY)
@Retention(AnnotationRetention.RUNTIME)
@Constraint(validatedBy = [IbanValidator::class])
annotation class ValidIban(
    val message: String = "Invalid IBAN format",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = []
)

/**
 * Validator for IBAN format
 * Implements basic IBAN validation (length and character check)
 */
class IbanValidator : ConstraintValidator<ValidIban, String> {
    
    override fun isValid(value: String?, context: ConstraintValidatorContext): Boolean {
        if (value.isNullOrBlank()) return false
        
        val iban = value.replace(" ", "").uppercase()
        
        // Basic validation: 15-34 characters, starts with 2 letters followed by 2 digits
        if (!iban.matches(Regex("^[A-Z]{2}[0-9]{2}[A-Z0-9]+$"))) return false
        if (iban.length !in 15..34) return false
        
        // More sophisticated check could include checksum validation
        return true
    }
}
