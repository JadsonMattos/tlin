package com.portfolio.antifraud.audit.messaging

import com.fasterxml.jackson.databind.ObjectMapper
import com.portfolio.antifraud.audit.domain.AuditEntry
import com.portfolio.antifraud.audit.domain.AuditRepository
import com.portfolio.antifraud.contracts.model.RiskDecisionEvent
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component
import java.time.Instant

@Component
class AuditConsumer(
    private val auditRepository: AuditRepository,
    private val objectMapper: ObjectMapper,
) {
    @KafkaListener(
        topics = ["\${topics.risk-decision}"],
        groupId = "\${spring.application.name}",
    )
    fun consume(event: RiskDecisionEvent) {
        val payload = objectMapper.writeValueAsString(event)
        auditRepository.save(
            AuditEntry(
                transactionId = event.transactionId,
                eventType = "RISK_DECISION",
                payload = payload,
                createdAt = Instant.now(),
            ),
        )
    }
}
