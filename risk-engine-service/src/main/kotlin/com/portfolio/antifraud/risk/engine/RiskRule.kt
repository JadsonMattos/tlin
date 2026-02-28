package com.portfolio.antifraud.risk.engine

import com.portfolio.antifraud.contracts.model.FeatureCalculatedEvent

fun interface RiskRule {
    fun evaluate(event: FeatureCalculatedEvent): RuleResult
}

data class RuleResult(
    val scoreImpact: Int,
    val reasonCode: String?,
)
