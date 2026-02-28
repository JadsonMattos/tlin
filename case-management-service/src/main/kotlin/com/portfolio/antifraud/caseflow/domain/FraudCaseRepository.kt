package com.portfolio.antifraud.caseflow.domain

import org.springframework.data.jpa.repository.JpaRepository

interface FraudCaseRepository : JpaRepository<FraudCase, Long>
