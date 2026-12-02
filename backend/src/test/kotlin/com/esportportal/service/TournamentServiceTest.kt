package com.esportportal.service

import com.esportportal.persistence.entity.TournamentEntity
import com.esportportal.persistence.repository.TournamentRepository
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.junit.jupiter.api.Assertions.assertThrows
import org.springframework.data.domain.Pageable
import com.esportportal.exception.InvalidParameterException
import com.esportportal.exception.ResourceNotFoundException
import com.esportportal.persistence.entity.GameEntity
import org.mockito.Mockito.`when`
import java.util.Optional
import kotlin.test.assertEquals

class TournamentServiceTest {
    private val tournamentRepository = mock(TournamentRepository::class.java)
    private val tournamentService = TournamentService(tournamentRepository)

    @Test
    fun shouldThrowExceptionForBadGame() {
        assertThrows(InvalidParameterException::class.java) {
            tournamentService.getAllTournaments(game = "valorant", name = null, status = null, pageable = Pageable.unpaged())
        }
    }

    @Test
    fun shouldThrowExceptionWhenTournamentNotFound() {
        `when`(tournamentRepository.findById(999L))
            .thenReturn(Optional.empty())


        assertThrows(ResourceNotFoundException::class.java) {
            tournamentService.getTournamentById(999L)
        }
    }

    @Test
    fun shouldReturnTournamentById() {
        val tournament = TournamentEntity()
        tournament.id = 1L
        tournament.name = "IEM Katowice"
        tournament.startDate = null
        tournament.endDate = null
        tournament.status = null

        val game = GameEntity()
        game.slug = "cs2"

        tournament.game = game

        `when`(tournamentRepository.findById(1L))
            .thenReturn(Optional.of(tournament))

        val result = tournamentService.getTournamentById(1L)

        assertEquals(1L, result.id)
        assertEquals("IEM Katowice", result.name)
        assertEquals("cs2", result.gameSlug)



    }
}