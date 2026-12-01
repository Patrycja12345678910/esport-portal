package com.esportportal.controller

import com.esportportal.dto.CompareResponseDto
import com.esportportal.dto.RankingResponseDto
import com.esportportal.service.RankingService
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.mockito.Mockito.`when`
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.mockito.Mockito.verify
import com.esportportal.service.CompareService
import com.esportportal.config.TestSecurityConfig
import com.esportportal.exception.InvalidParameterException

@WebMvcTest(CompareController::class)
@ActiveProfiles("test")
@Import(TestSecurityConfig::class)
class CompareControllerTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @MockitoBean
    lateinit var compareService: CompareService

    @Test
    fun shouldCompareTeamsCorrectly() {
        val team1 = RankingResponseDto(
            position = 1,
            teamId = 1L,
            teamName = "NAVI",
            matchesPlayed = 4,
            wins = 3,
            losses = 1,
            winRate = 75f
        )

        val team2 = RankingResponseDto(
            position = 2,
            teamId = 2L,
            teamName = "G2",
            matchesPlayed = 4,
            wins = 1,
            losses = 3,
            winRate = 25f
        )

        val comparison = CompareResponseDto(
            team1 = team1,
            team2 = team2,
            headToHeadMatches = 2,
            team1Wins = 1,
            team2Wins = 1
        )

        `when`(compareService.compareTeam("cs2", 1L, 2L))
            .thenReturn(comparison)

        mockMvc.perform(
            get("/api/v1/compare")
                .param("game", "cs2")
                .param("team1Id", "1")
                .param("team2Id", "2")
        )


            .andExpect(status().isOk)
            .andExpect(jsonPath("$.team1.teamName").value("NAVI"))
            .andExpect(jsonPath("$.team2.teamName").value("G2"))
            .andExpect(jsonPath("$.headToHeadMatches").value(2))
            .andExpect(jsonPath("$.team1Wins").value(1))
            .andExpect(jsonPath("$.team2Wins").value(1))
            .andExpect(jsonPath("$.team1.teamId").value(1))
            .andExpect(jsonPath("$.team2.teamId").value(2))
            .andExpect(jsonPath("$.team1.winRate").value(75.0))
            .andExpect(jsonPath("$.team2.winRate").value(25.0))

        verify(compareService).compareTeam("cs2", 1L, 2L)

    }

    @Test
    fun shouldReturnBadRequestWhenComparingSameTeam() {
        `when`(compareService.compareTeam("cs2", 1L, 1L))
            .thenThrow(InvalidParameterException("Nie można porównać drużyny z samą sobą"))

        mockMvc.perform(
            get("/api/v1/compare")
                .param("game", "cs2")
                .param("team1Id", "1")
                .param("team2Id", "1")
        )

            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").value("Nie można porównać drużyny z samą sobą"))
    }
}