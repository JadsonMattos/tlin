package com.portfolio.antifraud.feature.messaging

import com.portfolio.antifraud.contracts.model.FeatureCalculatedEvent
import com.portfolio.antifraud.contracts.model.TransactionRequestedEvent
import com.portfolio.antifraud.feature.service.FeatureComputationService
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class FeatureConsumer(
    private val featureComputationService: FeatureComputationService,
    private val featurePublisher: FeaturePublisher,
) {
    @KafkaListener(
        topics = ["\${topics.transaction-requested}"],
        groupId = "\${spring.application.name}",
    )
    fun handle(event: TransactionRequestedEvent) {
        val enriched: FeatureCalculatedEvent = featureComputationService.compute(event)
        featurePublisher.publish(enriched)
    }
}
