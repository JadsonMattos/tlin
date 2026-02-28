package com.portfolio.antifraud.decision.domain

import com.portfolio.antifraud.contracts.model.RiskDecision
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "risk_decisions")
class DecisionRecord(
    @Id
    @Column(name = "transaction_id")
    var transactionId: String,
    @Column(name = "score", nullable = false)
    var score: Int,
    @Enumerated(EnumType.STRING)
    @Column(name = "decision", nullable = false)
    var decision: RiskDecision,
    @Column(name = "reason_codes", nullable = false)
    var reasonCodes: String,
    @Column(name = "occurred_at", nullable = false)
    var occurredAt: Instant,
)
