package com.portfolio.antifraud.feature.messaging

import com.portfolio.antifraud.contracts.model.FeatureCalculatedEvent
import org.springframework.beans.factory.annotation.Value
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Component

@Component
class FeaturePublisher(
    private val kafkaTemplate: KafkaTemplate<String, FeatureCalculatedEvent>,
    @Value("\${topics.feature-calculated}") private val topic: String,
) {
    fun publish(event: FeatureCalculatedEvent) {
        kafkaTemplate.send(topic, event.transactionId, event)
    }
}
