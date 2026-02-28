package com.portfolio.antifraud.ingestion.config

import com.portfolio.antifraud.contracts.model.TransactionRequestedEvent
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.kafka.core.ProducerFactory

@Configuration
class KafkaConfig {
    @Bean
    fun transactionProducerFactory(
        producerFactory: ProducerFactory<String, Any>,
    ): ProducerFactory<String, TransactionRequestedEvent> {
        @Suppress("UNCHECKED_CAST")
        return producerFactory as ProducerFactory<String, TransactionRequestedEvent>
    }

    @Bean
    fun transactionKafkaTemplate(
        producerFactory: ProducerFactory<String, TransactionRequestedEvent>,
    ): KafkaTemplate<String, TransactionRequestedEvent> = KafkaTemplate(producerFactory)
}
