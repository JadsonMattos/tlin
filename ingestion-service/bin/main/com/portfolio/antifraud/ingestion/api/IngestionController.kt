package com.portfolio.antifraud.ingestion.api

import com.portfolio.antifraud.contracts.model.TransactionRequestedEvent
import com.portfolio.antifraud.ingestion.messaging.IngestionPublisher
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/transactions")
class IngestionController(
    private val ingestionPublisher: IngestionPublisher,
) {
    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    fun ingest(@RequestBody event: TransactionRequestedEvent) {
        ingestionPublisher.publish(event)
    }
}
