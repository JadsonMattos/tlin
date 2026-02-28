package com.portfolio.antifraud.decision.domain

import org.springframework.data.jpa.repository.JpaRepository

interface DecisionRepository : JpaRepository<DecisionRecord, String>
