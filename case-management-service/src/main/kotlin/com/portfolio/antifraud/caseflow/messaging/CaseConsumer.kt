package com.portfolio.antifraud.caseflow.messaging

import com.portfolio.antifraud.caseflow.domain.CaseStatus
import com.portfolio.antifraud.caseflow.domain.FraudCase
import com.portfolio.antifraud.caseflow.domain.FraudCaseRepository
import com.portfolio.antifraud.contracts.model.RiskDecision
import com.portfolio.antifraud.contracts.model.RiskDecisionEvent
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component
import java.time.Instant

@Component
class CaseConsumer(
    private val fraudCaseRepository: FraudCaseRepository,
) {
    @KafkaListener(
        topics = ["\${topics.risk-decision}"],
        groupId = "\${spring.application.name}",
    )
    fun consume(event: RiskDecisionEvent) {
        if (event.decision != RiskDecision.REVIEW) return
        val priority = if (event.score >= 500) "HIGH" else "MEDIUM"
        fraudCaseRepository.save(
            FraudCase(
                transactionId = event.transactionId,
                priority = priority,
                status = CaseStatus.OPEN,
                createdAt = Instant.now(),
            ),
        )
    }
}
