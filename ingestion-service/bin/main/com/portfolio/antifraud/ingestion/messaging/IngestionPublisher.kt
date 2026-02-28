package com.portfolio.antifraud.ingestion.messaging

import com.portfolio.antifraud.contracts.model.TransactionRequestedEvent
import org.springframework.beans.factory.annotation.Value
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Component

@Component
class IngestionPublisher(
    private val kafkaTemplate: KafkaTemplate<String, TransactionRequestedEvent>,
    @Value("\${topics.transaction-requested}") private val topic: String,
) {
    fun publish(event: TransactionRequestedEvent) {
        kafkaTemplate.send(topic, event.transactionId, event)
    }
}
