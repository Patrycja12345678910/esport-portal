package com.esportportal.controller

import com.esportportal.service.MatchService
import com.esportportal.config.TestSecurityConfig
import com.esportportal.dto.MatchResponseDto
import com.esportportal.exception.ResourceNotFoundException
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.context.annotation.Import
import org.springframework.test.context.ActiveProfiles
import org.mockito.Mockito.`when`
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import com.esportportal.exception.InvalidParameterException
import org.springframework.data.domain.PageImpl
import java.time.LocalDate
import org.springframework.data.domain.Page
import org.mockito.Mockito.verify

@WebMvcTest(MatchController::class)
@ActiveProfiles("test")
@Import(TestSecurityConfig::class)
class MatchControllerTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @MockitoBean
    lateinit var matchService: MatchService

    @Test
    fun shouldReturnMatchById() {
        val match = MatchResponseDto(
            id = 1L,
            tournamentName = "IEM Katowice",
            homeTeamName = "NAVI",
            awayTeamName = "G2",
            scheduledAt = null,
            status = "finished",
            homeScore = 2,
            awayScore = 1,
            gameSlug = "cs2",
            tournamentId = 1L
        )

        `when`(matchService.getMatchById(1L))
            .thenReturn(match)

        mockMvc.perform(get("/api/v1/matches/1"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(1L))
            .andExpect(jsonPath("$.tournamentName").value("IEM Katowice"))
            .andExpect(jsonPath("$.homeTeamName").value("NAVI"))
            .andExpect(jsonPath("$.awayTeamName").value("G2"))
            .andExpect(jsonPath("$.scheduledAt").doesNotExist())
            .andExpect(jsonPath("$.status").value("finished"))
            .andExpect(jsonPath("$.homeScore").value(2))
            .andExpect(jsonPath("$.awayScore").value(1))
            .andExpect(jsonPath("$.gameSlug").value("cs2"))
            .andExpect(jsonPath("$.tournamentId").value(1L))

    }

    @Test
    fun shouldReturnNotFoundWhenMatchDoesNotExist() {
        `when`(matchService.getMatchById(999L))
            .thenThrow(ResourceNotFoundException("Nie znaleziono meczu o ID 999"))

        mockMvc.perform(get("/api/v1/matches/999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.title").value("Not Found"))
            .andExpect(jsonPath("$.detail").value("Nie znaleziono meczu o ID 999"))
    }

    @Test
    fun shouldReturnBadRequestForInvalidGame() {
        val pageable = PageRequest.of(
            0, 20, Sort.by(Sort.Direction.DESC, "scheduledAt", "id")
        )
        `when`(matchService.getAllMatches(null, null, "valorant", null, pageable))
            .thenThrow(InvalidParameterException("Nieobsługiwana gra: valorant"))

        mockMvc.perform(get("/api/v1/matches").param("game", "valorant"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").value("Nieobsługiwana gra: valorant"))

    }

    @Test
    fun shouldReturnPaginatedMatches() {

        val pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "scheduledAt", "id"))
        val match = MatchResponseDto(
            id = 1L,
            tournamentName = "IEM Katowice",
            homeTeamName = "NAVI",
            awayTeamName = "G2",
            scheduledAt = null,
            status = "finished",
            homeScore = 2,
            awayScore = 1,
            gameSlug = "cs2",
            tournamentId = 1L
        )

        val page = PageImpl(listOf(match), pageable, 1L)
        `when`(matchService.getAllMatches(null, null, null, null, pageable))
            .thenReturn(page)

        mockMvc.perform(
            get("/api/v1/matches")
                .param("page", "0")
                .param("size", "10")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.content[0].id").value(1))
            .andExpect(jsonPath("$.content[0].homeTeamName").value("NAVI"))
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.totalPages").value(1))
            .andExpect(jsonPath("$.size").value(10))
            .andExpect(jsonPath("$.number").value(0))

    }

    @Test
    fun shouldPassFiltersToService() {
        val date = LocalDate.of(2026, 11, 23)
        val pageable = PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "scheduledAt", "id"))

        val page = Page.empty<MatchResponseDto>(pageable)

        `when`(matchService.getAllMatches(date, 1L, "cs2", "finished", pageable))
            .thenReturn(page)

        mockMvc.perform(
            get("/api/v1/matches")
                .param("date", "2026-11-23")
                .param("tournamentId", "1")
                .param("game", "cs2")
                .param("status", "finished")
        )
            .andExpect(status().isOk())
        verify(matchService).getAllMatches(date, 1L, "cs2", "finished", pageable)
    }

}