package com.esportportal.controller

import com.esportportal.config.TestSecurityConfig
import com.esportportal.dto.RankingResponseDto
import com.esportportal.exception.InvalidParameterException
import com.esportportal.service.RankingService
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.mockito.Mockito.`when`
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.mockito.Mockito.verify
import com.esportportal.analytics.EloEvaluationService

@WebMvcTest(RankingController::class)
@ActiveProfiles("test")
@Import(TestSecurityConfig::class)
class RankingControllerTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var rankingService: RankingService

    @MockitoBean
    private lateinit var eloEvaluationService: EloEvaluationService

    @Test
    fun shouldReturnRankings() {
        val team1 = RankingResponseDto(
            position = 1,
            teamId = 1L,
            teamName = "NAVI",
            matchesPlayed = 4,
            wins = 3,
            losses = 1,
            winRate = 75f,
            rating = 1530.0
        )

        val team2 = RankingResponseDto(
            position = 2,
            teamId = 2L,
            teamName = "G2",
            matchesPlayed = 4,
            wins = 1,
            losses = 3,
            winRate = 25f,
            rating = 1470.0
        )

        `when`(rankingService.getRankings("cs2"))
            .thenReturn(listOf(team1, team2))

        mockMvc.perform(get("/api/v1/rankings").param("game", "cs2"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].position").value(1))
            .andExpect(jsonPath("$[1].position").value(2))
            .andExpect(jsonPath("$[0].teamId").value(1))
            .andExpect(jsonPath("$[1].teamId").value(2))
            .andExpect(jsonPath("$[0].teamName").value("NAVI"))
            .andExpect(jsonPath("$[1].teamName").value("G2"))
            .andExpect(jsonPath("$[0].matchesPlayed").value(4))
            .andExpect(jsonPath("$[1].matchesPlayed").value(4))
            .andExpect(jsonPath("$[0].wins").value(3))
            .andExpect(jsonPath("$[1].wins").value(1))
            .andExpect(jsonPath("$[0].losses").value(1))
            .andExpect(jsonPath("$[1].losses").value(3))
            .andExpect(jsonPath("$[0].winRate").value(75.0))
            .andExpect(jsonPath("$[1].winRate").value(25.0))
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].rating").value(1530.0))
            .andExpect(jsonPath("$[1].rating").value(1470.0))

        verify(rankingService).getRankings("cs2")


    }

    @Test
    fun shouldReturnBadRequestForInvalidGame() {
        `when`(rankingService.getRankings("valorant"))
            .thenThrow(InvalidParameterException("Nieobsługiwana gra: valorant"))

        mockMvc.perform(get("/api/v1/rankings").param("game", "valorant"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").value("Nieobsługiwana gra: valorant"))
    }
}