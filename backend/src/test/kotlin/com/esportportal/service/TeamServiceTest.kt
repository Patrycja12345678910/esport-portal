package com.esportportal.service

import com.esportportal.persistence.repository.TeamRepository
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.springframework.data.domain.Pageable
import org.junit.jupiter.api.Assertions.assertThrows
import com.esportportal.exception.InvalidParameterException
import com.esportportal.exception.ResourceNotFoundException
import com.esportportal.persistence.entity.TeamEntity
import org.mockito.Mockito.`when`
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import java.util.Optional
import kotlin.test.assertEquals
import org.junit.jupiter.api.Assertions.assertNull


class TeamServiceTest {
    private val teamRepository = mock(TeamRepository::class.java)
    private val teamService = TeamService(teamRepository)

    @Test
    fun shouldThrowExceptionForBadGame() {
        assertThrows(InvalidParameterException::class.java) {
            teamService.getAllTeams(game = "valorant", name = null, pageable = Pageable.unpaged())

        }
    }

    @Test
    fun shouldThrowExceptionForInvalidSortField() {
        val pageable = PageRequest.of(0, 20, Sort.by("invalidField"))
        assertThrows(InvalidParameterException::class.java) {
            teamService.getAllTeams(game = "cs2", name = null, pageable = pageable)
        }
    }

    @Test
    fun shouldReturnTeamById() {

        val team = TeamEntity()
        team.id = 1L
        team.name = "NAVI"
        team.acronym = "NAVI"
        team.country = "UA"
        team.logoUrl = null

        `when`(teamRepository.findById(1L)).thenReturn(Optional.of(team))

        val result = teamService.getTeamById(1L)

        assertEquals(1L, result.id)
        assertEquals("NAVI", result.name)
        assertEquals("NAVI", result.acronym)
        assertEquals("UA", result.country)
        assertNull(result.logoUrl)

    }

    @Test
    fun shouldThrowExceptionWhenTeamNotFound() {
        `when`(teamRepository.findById(999L))
            .thenReturn(Optional.empty())

        assertThrows(ResourceNotFoundException::class.java) {
            teamService.getTeamById(999L)
        }
    }
}
