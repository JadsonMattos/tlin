package com.portfolio.antifraud.risk.messaging

import com.portfolio.antifraud.contracts.model.RiskDecisionEvent
import org.springframework.beans.factory.annotation.Value
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Component

@Component
class RiskDecisionPublisher(
    private val kafkaTemplate: KafkaTemplate<String, RiskDecisionEvent>,
    @Value("\${topics.risk-decision}") private val topic: String,
) {
    fun publish(event: RiskDecisionEvent) {
        kafkaTemplate.send(topic, event.transactionId, event)
    }
}
