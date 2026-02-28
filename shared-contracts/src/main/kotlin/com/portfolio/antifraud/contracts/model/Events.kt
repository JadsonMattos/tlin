package com.portfolio.antifraud.contracts.model

import java.math.BigDecimal
import java.time.Instant

enum class RiskDecision {
    APPROVE,
    REVIEW,
    BLOCK,
}

data class TransactionRequestedEvent(
    val eventId: String,
    val transactionId: String,
    val accountId: String,
    val deviceId: String,
    val amount: BigDecimal,
    val currency: String,
    val ipAddress: String,
    val merchantCategory: String,
    val occurredAt: Instant,
)

data class FeatureCalculatedEvent(
    val eventId: String,
    val transactionId: String,
    val accountId: String,
    val amount: BigDecimal,
    val velocity1m: Int,
    val velocity5m: Int,
    val amountDeviationScore: Double,
    val newDevice: Boolean,
    val geolocationMismatch: Boolean,
    val occurredAt: Instant,
)

data class RiskDecisionEvent(
    val eventId: String,
    val transactionId: String,
    val score: Int,
    val decision: RiskDecision,
    val reasonCodes: List<String>,
    val occurredAt: Instant,
)
