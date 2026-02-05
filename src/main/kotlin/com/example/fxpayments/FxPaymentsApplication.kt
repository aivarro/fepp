package com.example.fxpayments

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class FxPaymentsApplication

fun main(args: Array<String>) {
    runApplication<FxPaymentsApplication>(*args)
}