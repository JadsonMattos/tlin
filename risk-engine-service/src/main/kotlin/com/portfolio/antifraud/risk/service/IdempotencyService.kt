package com.portfolio.antifraud.risk.service

import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Service
import java.time.Duration

@Service
class IdempotencyService(
    private val redisTemplate: StringRedisTemplate,
) {
    fun alreadyProcessed(transactionId: String): Boolean =
        redisTemplate.hasKey(key(transactionId)) == true

    fun markProcessed(transactionId: String) {
        redisTemplate.opsForValue().set(key(transactionId), "1", Duration.ofHours(24))
    }

    private fun key(transactionId: String): String = "idempotency:risk:$transactionId"
}
