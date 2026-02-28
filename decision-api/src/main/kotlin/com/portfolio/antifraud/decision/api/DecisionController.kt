package com.portfolio.antifraud.decision.api

import com.portfolio.antifraud.contracts.model.RiskDecision
import com.portfolio.antifraud.decision.domain.DecisionRepository
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.time.Instant

@RestController
@RequestMapping("/v1/decisions")
class DecisionController(
    private val decisionRepository: DecisionRepository,
) {
    @GetMapping("/{transactionId}")
    fun getDecision(@PathVariable transactionId: String): DecisionResponse =
        decisionRepository.findById(transactionId)
            .map {
                DecisionResponse(
                    transactionId = it.transactionId,
                    score = it.score,
                    decision = it.decision,
                    reasonCodes = it.reasonCodes.split(",").filter { code -> code.isNotBlank() },
                    occurredAt = it.occurredAt,
                )
            }
            .orElseThrow { DecisionNotFoundException(transactionId) }
}

data class DecisionResponse(
    val transactionId: String,
    val score: Int,
    val decision: RiskDecision,
    val reasonCodes: List<String>,
    val occurredAt: Instant,
)

@ResponseStatus(HttpStatus.NOT_FOUND)
class DecisionNotFoundException(transactionId: String) : RuntimeException("Decision not found for $transactionId")
