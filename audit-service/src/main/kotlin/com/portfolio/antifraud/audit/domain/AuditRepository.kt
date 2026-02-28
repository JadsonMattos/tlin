package com.portfolio.antifraud.audit.domain

import org.springframework.data.jpa.repository.JpaRepository

interface AuditRepository : JpaRepository<AuditEntry, Long>
