package com.portfolio.antifraud.risk.engine

import com.portfolio.antifraud.contracts.model.FeatureCalculatedEvent
import org.springframework.stereotype.Component

@Component
class Rules {
    val activeRules: List<RiskRule> = listOf(
        RiskRule { event ->
            if (event.velocity1m >= 4) RuleResult(280, "VELOCITY_1M_SPIKE") else RuleResult(0, null)
        },
        RiskRule { event ->
            if (event.velocity5m >= 8) RuleResult(220, "VELOCITY_5M_SPIKE") else RuleResult(0, null)
        },
        RiskRule { event ->
            if (event.newDevice) RuleResult(170, "NEW_DEVICE") else RuleResult(0, null)
        },
        RiskRule { event ->
            if (event.geolocationMismatch) RuleResult(140, "GEO_MISMATCH") else RuleResult(0, null)
        },
        RiskRule { event ->
            if (event.amountDeviationScore >= 2.4) RuleResult(190, "AMOUNT_DEVIATION") else RuleResult(0, null)
        },
    )
}
