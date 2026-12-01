package com.esportportal.controller

import com.esportportal.config.TestSecurityConfig
import com.esportportal.dto.PlayerResponseDto
import com.esportportal.service.PlayerService
import org.junit.jupiter.api.Test
import org.mockito.Mockito.verify
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.mockito.Mockito.`when`
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get

@WebMvcTest(PlayerController::class)
@ActiveProfiles("test")
@Import(TestSecurityConfig::class)
class PlayerControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var playerService: PlayerService

    @Test
    fun shouldReturnPlayerById() {
        val player = PlayerResponseDto(
            id = 1L,
            nickname = "siuhy",
            firstName = "Kamil",
            lastName = "Szkaradek",
            nationality = "PL"
        )

        `when`(playerService.getPlayerById(1))
            .thenReturn(player)

        mockMvc.perform(get("/api/v1/players/1"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.nickname").value("siuhy"))
            .andExpect(jsonPath("$.firstName").value("Kamil"))
            .andExpect(jsonPath("$.lastName").value("Szkaradek"))
            .andExpect(jsonPath("$.nationality").value("PL"))
    }

    @Test
    fun shouldReturnPaginatedPlayers() {
        val pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "nickname", "id"))
        val player = PlayerResponseDto(
            id = 1L,
            nickname = "siuhy",
            firstName = "Kamil",
            lastName = "Szkaradek",
            nationality = "PL"
        )

        val page = PageImpl(listOf(player), pageable, 1)
        `when`(playerService.getAllPlayers(1L, "siuhy", "PL", pageable))
            .thenReturn(page)

        mockMvc.perform(
            get("/api/v1/players")
                .param("teamId", "1")
                .param("nickname", "siuhy")
                .param("nationality", "PL")
                .param("page", "0")
                .param("size", "10")
        )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].id").value(1))
            .andExpect(jsonPath("$.content[0].nickname").value("siuhy"))
            .andExpect(jsonPath("$.content[0].nationality").value("PL"))
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.totalPages").value(1))
            .andExpect(jsonPath("$.size").value(10))
            .andExpect(jsonPath("$.number").value(0))

        verify(playerService).getAllPlayers(1, "siuhy", "PL", pageable)
    }
}