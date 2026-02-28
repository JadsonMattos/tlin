package com.portfolio.antifraud.contracts

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.nio.file.Files
import java.nio.file.Path

class ContractSchemaPresenceTest {
    private val mapper = ObjectMapper().registerKotlinModule()

    @Test
    fun `all event schemas have required fields`() {
        val schemaPaths =
            listOf(
                Path.of("../docs/events/transaction-requested.schema.json"),
                Path.of("../docs/events/feature-calculated.schema.json"),
                Path.of("../docs/events/risk-decision.schema.json"),
            )

        schemaPaths.forEach { schema ->
            assertTrue(Files.exists(schema), "Schema not found: $schema")
            val tree = mapper.readTree(Files.readString(schema))
            assertTrue(tree.has("\$id"), "Schema must have \$id: $schema")
            assertTrue(tree.has("required"), "Schema must declare required fields: $schema")
            assertTrue(tree.get("required").size() > 0, "Schema required should not be empty: $schema")
        }
    }
}
