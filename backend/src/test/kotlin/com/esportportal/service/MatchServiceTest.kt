package com.esportportal.service

import com.esportportal.dto.MatchResponseDto
import com.esportportal.exception.InvalidParameterException
import com.esportportal.exception.ResourceNotFoundException
import com.esportportal.persistence.entity.MatchEntity
import com.esportportal.persistence.entity.TeamEntity
import com.esportportal.persistence.repository.MatchRepository
import org.junit.jupiter.api.Assertions.assertThrows
import org.mockito.Mockito.mock
import org.springframework.data.domain.Pageable
import org.junit.jupiter.api.Test
import org.mockito.Mockito.`when`
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import kotlin.test.assertEquals

class MatchServiceTest {
    private val matchRepository = mock(MatchRepository::class.java)
    private val matchService = MatchService(matchRepository)

    @Test
    fun shouldThrowExceptionForBadGame() {
        assertThrows(InvalidParameterException::class.java) {
            matchService.getAllMatches(date =null, tournamentId = null, game = "valorant", status = null, pageable = Pageable.unpaged())
        }
    }

    @Test
    fun shouldThrowExceptionForInvalidStatus() {
        assertThrows(InvalidParameterException::class.java) {
            matchService.getAllMatches(date = null, tournamentId = null ,game = "cs2", status = "invalid", pageable = Pageable.unpaged())
        }
    }

    @Test
    fun shouldThrowExceptionForInvalidTournamentId() {
        assertThrows(InvalidParameterException::class.java) {
            matchService.getAllMatches(date = null, tournamentId = -1L ,game = "cs2", status = null, pageable = Pageable.unpaged())
        }
    }

    @Test
    fun shouldThrowExceptionForInvalidSortField() {
        val pageable = PageRequest.of(0, 20, Sort.by("invalidField"))
        assertThrows(InvalidParameterException::class.java) {
            matchService.getAllMatches(date = null, tournamentId = null, game = "cs2", status = null, pageable = pageable)
        }
    }

    @Test
    fun shouldReturnMatchById() {
        val team1 = TeamEntity(id = 1L, name = "NAVI")
        val team2 = TeamEntity(id = 2L, name = "G2")

        val match = MatchEntity()
        match.id = 1L
        match.homeTeam = team1
        match.awayTeam = team2
        match.homeScore = 2
        match.awayScore = 1
        match.status = "finished"

        `when`(matchRepository.findByIdAndDeletedAtIsNull(1L))
            .thenReturn(match)

        val result = matchService.getMatchById(1L)

        assertEquals(1L, result.id)
        assertEquals("NAVI", result.homeTeamName)
        assertEquals("G2", result.awayTeamName)
        assertEquals(2, result.homeScore)
        assertEquals(1, result.awayScore)
        assertEquals("finished", result.status)
    }

    @Test
    fun shouldThrowExceptionWhenMatchNotFound() {
        `when`(matchRepository.findByIdAndDeletedAtIsNull(999L))
            .thenReturn(null)

        assertThrows(ResourceNotFoundException::class.java) {
            matchService.getMatchById(999L)
        }
    }
}