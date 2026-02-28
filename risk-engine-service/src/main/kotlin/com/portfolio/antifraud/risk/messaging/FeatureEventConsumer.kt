package com.portfolio.antifraud.risk.messaging

import com.portfolio.antifraud.contracts.model.FeatureCalculatedEvent
import com.portfolio.antifraud.risk.service.IdempotencyService
import com.portfolio.antifraud.risk.service.RetryableRiskProcessor
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class FeatureEventConsumer(
    private val idempotencyService: IdempotencyService,
    private val retryableRiskProcessor: RetryableRiskProcessor,
) {
    @KafkaListener(
        topics = ["\${topics.feature-calculated}"],
        groupId = "\${spring.application.name}",
    )
    fun consume(event: FeatureCalculatedEvent) {
        if (idempotencyService.alreadyProcessed(event.transactionId)) return
        retryableRiskProcessor.process(event)
        idempotencyService.markProcessed(event.transactionId)
    }
}
