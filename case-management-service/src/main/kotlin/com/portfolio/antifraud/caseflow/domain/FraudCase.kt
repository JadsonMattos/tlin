package com.portfolio.antifraud.caseflow.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

enum class CaseStatus {
    OPEN,
    IN_REVIEW,
    CLOSED,
}

@Entity
@Table(name = "fraud_cases")
class FraudCase(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(name = "transaction_id", nullable = false)
    var transactionId: String,
    @Column(name = "priority", nullable = false)
    var priority: String,
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    var status: CaseStatus = CaseStatus.OPEN,
    @Column(name = "created_at", nullable = false)
    var createdAt: Instant = Instant.now(),
)
