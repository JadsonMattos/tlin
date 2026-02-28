package com.portfolio.antifraud.risk

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.retry.annotation.EnableRetry

@SpringBootApplication
@EnableRetry
class RiskEngineServiceApplication

fun main(args: Array<String>) {
    runApplication<RiskEngineServiceApplication>(*args)
}
