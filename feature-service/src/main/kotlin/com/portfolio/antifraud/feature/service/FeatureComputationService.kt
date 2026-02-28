package com.portfolio.antifraud.feature.service

import com.portfolio.antifraud.contracts.model.FeatureCalculatedEvent
import com.portfolio.antifraud.contracts.model.TransactionRequestedEvent
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Duration
import java.time.Instant
import java.util.UUID

@Service
class FeatureComputationService(
    private val redisTemplate: StringRedisTemplate,
) {
    fun compute(event: TransactionRequestedEvent): FeatureCalculatedEvent {
        val velocity1m = incrementCounter(event.accountId, "1m", Duration.ofMinutes(1))
        val velocity5m = incrementCounter(event.accountId, "5m", Duration.ofMinutes(5))
        val amountDeviation = amountDeviation(event.amount)
        val newDevice = markAndCheckDevice(event.accountId, event.deviceId)
        val geolocationMismatch = event.ipAddress.startsWith("200.")

        return FeatureCalculatedEvent(
            eventId = UUID.randomUUID().toString(),
            transactionId = event.transactionId,
            accountId = event.accountId,
            amount = event.amount,
            velocity1m = velocity1m,
            velocity5m = velocity5m,
            amountDeviationScore = amountDeviation,
            newDevice = newDevice,
            geolocationMismatch = geolocationMismatch,
            occurredAt = Instant.now(),
        )
    }

    private fun incrementCounter(accountId: String, window: String, ttl: Duration): Int {
        val key = "velocity:$accountId:$window"
        val counter = redisTemplate.opsForValue().increment(key) ?: 1L
        redisTemplate.expire(key, ttl)
        return counter.toInt()
    }

    private fun amountDeviation(amount: BigDecimal): Double {
        val baseline = BigDecimal("350.00")
        if (baseline.compareTo(BigDecimal.ZERO) == 0) return 0.0
        return amount.divide(baseline, 4, RoundingMode.HALF_UP).toDouble()
    }

    private fun markAndCheckDevice(accountId: String, deviceId: String): Boolean {
        val key = "device:$accountId:$deviceId"
        val seen = redisTemplate.hasKey(key)
        if (!seen) {
            redisTemplate.opsForValue().set(key, "1", Duration.ofDays(30))
        }
        return seen != true
    }
}
