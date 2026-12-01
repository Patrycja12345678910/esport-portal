package com.esportportal.controller

import com.esportportal.config.TestSecurityConfig
import com.esportportal.dto.TournamentResponseDto
import com.esportportal.service.TournamentService
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.mockito.Mockito.`when`
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.mockito.Mockito.verify


@WebMvcTest(TournamentController::class)
@ActiveProfiles("test")
@Import(TestSecurityConfig::class)
class TournamentControllerTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @MockitoBean
    lateinit var tournamentService: TournamentService

    @Test
    fun shouldReturnTournamentById() {
        val tournament = TournamentResponseDto(
            id = 1L,
            name = "IEM Katowice",
            startDate = null,
            endDate = null,
            status = "finished",
            gameSlug = "cs2"
        )

        `when`(tournamentService.getTournamentById(1L))
            .thenReturn(tournament)

        mockMvc.perform(get("/api/v1/tournaments/1"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.name").value("IEM Katowice"))
            .andExpect(jsonPath("$.startDate").doesNotExist())
            .andExpect(jsonPath("$.endDate").doesNotExist())
            .andExpect(jsonPath("$.status").value("finished"))
            .andExpect(jsonPath("$.gameSlug").value("cs2"))

    }

    @Test
    fun shouldReturnPaginatedTournaments() {
        val pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "startDate", "id"))
        val tournament = TournamentResponseDto(
            id = 1L,
            name = "IEM Katowice",
            startDate = null,
            endDate = null,
            status = "finished",
            gameSlug = "cs2"
        )

        val page = PageImpl(listOf(tournament), pageable, 1L)
        `when`(tournamentService.getAllTournaments(game = "cs2", name = "IEM Katowice", status = "finished", pageable))
            .thenReturn(page)

        mockMvc.perform(
            get("/api/v1/tournaments")
                .param("game", "cs2")
                .param("name", "IEM Katowice")
                .param("status", "finished")
                .param("page", "0")
                .param("size", "10")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.content[0].id").value(1))
            .andExpect(jsonPath("$.content[0].name").value("IEM Katowice"))
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.totalPages").value(1))
            .andExpect(jsonPath("$.size").value(10))
            .andExpect(jsonPath("$.number").value(0))

        verify(tournamentService).getAllTournaments("cs2", "IEM Katowice", "finished", pageable)

    }

}