package com.portfolio.antifraud.risk.service

import com.portfolio.antifraud.contracts.model.FeatureCalculatedEvent
import com.portfolio.antifraud.contracts.model.RiskDecision
import com.portfolio.antifraud.contracts.model.RiskDecisionEvent
import com.portfolio.antifraud.risk.engine.RuleCatalog
import com.portfolio.antifraud.risk.engine.Rules
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.UUID

@Service
class RiskScoringService(
    private val rules: Rules,
    private val ruleCatalog: RuleCatalog,
) {
    @CircuitBreaker(name = "riskScoring", fallbackMethod = "fallbackDecision")
    fun score(event: FeatureCalculatedEvent): RiskDecisionEvent {
        var score = 0
        val reasons = mutableListOf<String>()

        for (rule in rules.activeRules) {
            val result = rule.evaluate(event)
            score += result.scoreImpact
            result.reasonCode?.let { reasons.add(it) }
        }

        val decision =
            when {
                score >= 600 -> RiskDecision.BLOCK
                score >= 320 -> RiskDecision.REVIEW
                else -> RiskDecision.APPROVE
            }

        return RiskDecisionEvent(
            eventId = UUID.randomUUID().toString(),
            transactionId = event.transactionId,
            score = score.coerceIn(0, 1000),
            decision = decision,
            reasonCodes = reasons.ifEmpty { listOf("LOW_RISK_PROFILE") } + "RULESET:${ruleCatalog.version}",
            occurredAt = Instant.now(),
        )
    }

    @Suppress("UnusedPrivateMember")
    fun fallbackDecision(
        event: FeatureCalculatedEvent,
        throwable: Throwable,
    ): RiskDecisionEvent =
        RiskDecisionEvent(
            eventId = UUID.randomUUID().toString(),
            transactionId = event.transactionId,
            score = 500,
            decision = RiskDecision.REVIEW,
            reasonCodes = listOf("ENGINE_FALLBACK_REVIEW", throwable.javaClass.simpleName),
            occurredAt = Instant.now(),
        )
}
