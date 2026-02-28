package com.portfolio.antifraud.decision.messaging

import com.portfolio.antifraud.contracts.model.RiskDecisionEvent
import com.portfolio.antifraud.decision.domain.DecisionRecord
import com.portfolio.antifraud.decision.domain.DecisionRepository
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class DecisionConsumer(
    private val decisionRepository: DecisionRepository,
) {
    @KafkaListener(
        topics = ["\${topics.risk-decision}"],
        groupId = "\${spring.application.name}",
    )
    fun consume(event: RiskDecisionEvent) {
        val record =
            DecisionRecord(
                transactionId = event.transactionId,
                score = event.score,
                decision = event.decision,
                reasonCodes = event.reasonCodes.joinToString(","),
                occurredAt = event.occurredAt,
            )
        decisionRepository.save(record)
    }
}
