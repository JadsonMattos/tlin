package com.portfolio.antifraud.risk.config

import org.apache.kafka.clients.consumer.ConsumerRecord
import org.apache.kafka.common.TopicPartition
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.kafka.listener.DefaultErrorHandler
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer
import org.springframework.util.backoff.FixedBackOff

@Configuration
class KafkaReliabilityConfig {
    @Bean
    fun kafkaErrorHandler(kafkaTemplate: KafkaTemplate<String, Any>): DefaultErrorHandler {
        val recoverer =
            DeadLetterPublishingRecoverer(kafkaTemplate) { record: ConsumerRecord<*, *>, _ ->
                TopicPartition("${record.topic()}.dlq", record.partition())
            }

        return DefaultErrorHandler(recoverer, FixedBackOff(300L, 2L))
    }
}
