package com.portfolio.antifraud.decision.api

import com.portfolio.antifraud.contracts.model.RiskDecision
import com.portfolio.antifraud.decision.domain.DecisionRecord
import com.portfolio.antifraud.decision.domain.DecisionRepository
import org.junit.jupiter.api.Test
import org.mockito.BDDMockito.given
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.time.Instant
import java.util.Optional

@WebMvcTest(controllers = [DecisionController::class])
@AutoConfigureMockMvc
class DecisionControllerTest {
    @Autowired
    lateinit var mockMvc: MockMvc

    @MockBean
    lateinit var decisionRepository: DecisionRepository

    @Test
    @WithMockUser
    fun `should return decision by transaction id`() {
        given(decisionRepository.findById("tx-1"))
            .willReturn(
                Optional.of(
                    DecisionRecord(
                        transactionId = "tx-1",
                        score = 640,
                        decision = RiskDecision.BLOCK,
                        reasonCodes = "VELOCITY_1M_SPIKE,NEW_DEVICE",
                        occurredAt = Instant.parse("2026-02-28T10:00:00Z"),
                    ),
                ),
            )

        mockMvc.perform(get("/v1/decisions/tx-1"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.transactionId").value("tx-1"))
            .andExpect(jsonPath("$.decision").value("BLOCK"))
    }
}
