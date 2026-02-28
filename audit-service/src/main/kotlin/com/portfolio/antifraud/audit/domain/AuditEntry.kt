package com.portfolio.antifraud.audit.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "audit_entries")
class AuditEntry(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(name = "transaction_id", nullable = false)
    var transactionId: String,
    @Column(name = "event_type", nullable = false)
    var eventType: String,
    @Column(name = "payload", nullable = false, length = 4000)
    var payload: String,
    @Column(name = "created_at", nullable = false)
    var createdAt: Instant,
)
