package com.portfolio.antifraud.risk.api

import com.portfolio.antifraud.contracts.model.FeatureCalculatedEvent
import com.portfolio.antifraud.contracts.model.RiskDecisionEvent
import com.portfolio.antifraud.risk.service.RiskScoringService
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/risk")
class RiskScoringController(
    private val riskScoringService: RiskScoringService,
) {
    @PostMapping("/score")
    fun score(@RequestBody event: FeatureCalculatedEvent): RiskDecisionEvent = riskScoringService.score(event)
}
