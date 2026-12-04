package com.esportportal.controller

import com.esportportal.config.TestSecurityConfig
import com.esportportal.dto.TeamResponseDto
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import com.esportportal.service.TeamService
import org.junit.jupiter.api.Test
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.data.domain.PageImpl
import org.mockito.Mockito.`when`
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.mockito.Mockito.verify
import com.esportportal.analytics.TeamFormService

@WebMvcTest(TeamController::class)
@ActiveProfiles("test")
@Import(TestSecurityConfig::class)
class TeamControllerTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @MockitoBean
    lateinit var teamService: TeamService

    @MockitoBean
    lateinit var teamFormService: TeamFormService


    @Test
    fun shouldReturnTeamById() {
        val team = TeamResponseDto(
            id = 1L,
            name = "NAVI",
            acronym = "NAVI",
            country = "UA",
            logoUrl = null
        )

        `when`(teamService.getTeamById(1L))
            .thenReturn(team)

        mockMvc.perform(get("/api/v1/teams/1"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.name").value("NAVI"))
            .andExpect(jsonPath("$.acronym").value("NAVI"))
            .andExpect(jsonPath("$.country").value("UA"))
            .andExpect(jsonPath("$.logoUrl").doesNotExist())

    }


    @Test
    fun shouldReturnPaginatedTeams() {

        val pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "name", "id"))
        val team = TeamResponseDto(
            id = 1L,
            name = "NAVI",
            acronym = "navi",
            country = "UA",
            logoUrl = ""
        )

        val page = PageImpl(listOf(team), pageable, 1L)
        `when`(teamService.getAllTeams("cs2", "NAVI", pageable))
            .thenReturn(page)

        mockMvc.perform(
            get("/api/v1/teams")
                .param("game", "cs2")
                .param("name", "NAVI")
                .param("page", "0")
                .param("size", "10")


        )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].id").value(1))
            .andExpect(jsonPath("$.content[0].name").value("NAVI"))
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.totalPages").value(1))
            .andExpect(jsonPath("$.size").value(10))
            .andExpect(jsonPath("$.number").value(0))

        verify(teamService).getAllTeams("cs2", "NAVI", pageable)


    }


}