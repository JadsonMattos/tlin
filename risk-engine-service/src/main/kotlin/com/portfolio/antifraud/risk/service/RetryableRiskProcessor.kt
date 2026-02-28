package com.portfolio.antifraud.risk.service

import com.portfolio.antifraud.contracts.model.FeatureCalculatedEvent
import com.portfolio.antifraud.risk.messaging.RiskDecisionPublisher
import org.slf4j.LoggerFactory
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.retry.annotation.Backoff
import org.springframework.retry.annotation.Recover
import org.springframework.retry.annotation.Retryable
import org.springframework.stereotype.Service

@Service
class RetryableRiskProcessor(
    private val riskScoringService: RiskScoringService,
    private val riskDecisionPublisher: RiskDecisionPublisher,
    private val kafkaTemplate: KafkaTemplate<String, FeatureCalculatedEvent>,
) {
    private val logger = LoggerFactory.getLogger(javaClass)
    private val dlqTopic = "antifraud.feature.calculated.v1.dlq"

    @Retryable(
        maxAttempts = 3,
        backoff = Backoff(delay = 300, multiplier = 2.0),
    )
    fun process(event: FeatureCalculatedEvent) {
        val decision = riskScoringService.score(event)
        riskDecisionPublisher.publish(decision)
    }

    @Recover
    fun recover(
        throwable: Throwable,
        event: FeatureCalculatedEvent,
    ) {
        logger.error("Moving event to DLQ: {}", event.transactionId, throwable)
        kafkaTemplate.send(dlqTopic, event.transactionId, event)
    }
}
