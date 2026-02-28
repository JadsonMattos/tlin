package com.portfolio.antifraud.risk.service

import com.portfolio.antifraud.contracts.model.FeatureCalculatedEvent
import com.portfolio.antifraud.contracts.model.RiskDecision
import com.portfolio.antifraud.risk.engine.RuleCatalog
import com.portfolio.antifraud.risk.engine.Rules
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.Instant

class RiskScoringServiceTest {
    private val service = RiskScoringService(Rules(), RuleCatalog())

    @Test
    fun `should block when multiple high-risk signals are present`() {
        val event =
            FeatureCalculatedEvent(
                eventId = "evt-1",
                transactionId = "tx-1",
                accountId = "acc-1",
                amount = BigDecimal("1700.00"),
                velocity1m = 5,
                velocity5m = 12,
                amountDeviationScore = 3.1,
                newDevice = true,
                geolocationMismatch = true,
                occurredAt = Instant.now(),
            )

        val decision = service.score(event)

        assertEquals(RiskDecision.BLOCK, decision.decision)
        assertTrue(decision.score >= 600)
        assertTrue(decision.reasonCodes.any { it.startsWith("RULESET:") })
    }

    @Test
    fun `should approve low-risk transaction`() {
        val event =
            FeatureCalculatedEvent(
                eventId = "evt-2",
                transactionId = "tx-2",
                accountId = "acc-2",
                amount = BigDecimal("40.00"),
                velocity1m = 1,
                velocity5m = 1,
                amountDeviationScore = 0.3,
                newDevice = false,
                geolocationMismatch = false,
                occurredAt = Instant.now(),
            )

        val decision = service.score(event)

        assertEquals(RiskDecision.APPROVE, decision.decision)
        assertTrue(decision.score < 320)
    }
}
