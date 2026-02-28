package com.portfolio.antifraud.caseflow.api

import com.portfolio.antifraud.caseflow.domain.FraudCase
import com.portfolio.antifraud.caseflow.domain.FraudCaseRepository
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/cases")
class FraudCaseController(
    private val repository: FraudCaseRepository,
) {
    @GetMapping
    fun list(): List<FraudCase> = repository.findAll()
}
