package com.esportportal.service

import com.esportportal.exception.ResourceNotFoundException
import com.esportportal.persistence.entity.PlayerEntity
import com.esportportal.persistence.repository.PlayerRepository
import com.esportportal.persistence.repository.TeamRosterRepository
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.junit.jupiter.api.Assertions.assertThrows
import org.mockito.Mockito.`when`
import org.springframework.data.domain.Pageable
import java.util.Optional
import kotlin.test.assertEquals
import com.esportportal.exception.InvalidParameterException
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort

class PlayerServiceTest {
    private val playerRepository = mock(PlayerRepository::class.java)
    private val teamRosterRepository = mock(TeamRosterRepository::class.java)
    private val playerService = PlayerService(playerRepository, teamRosterRepository)

    @Test
    fun shouldThrowExceptionForInvalidTeamId() {
        assertThrows(InvalidParameterException::class.java) {
            playerService.getAllPlayers(teamId = -1L, nickname = null, nationality = null, pageable = Pageable.unpaged())
        }
    }

    @Test
    fun shouldThrowExceptionForInvalidSortField() {
        val pageable = PageRequest.of(0, 20, Sort.by("invalidField"))
        assertThrows(InvalidParameterException::class.java) {
            playerService.getAllPlayers(teamId = null, nickname = null, nationality = null, pageable = pageable)
        }
    }

    @Test
    fun shouldReturnPlayerById() {
        val player = PlayerEntity()
        player.nickname = "siuhy"
        player.id = 1L
        player.firstName = "Kamil"
        player.lastName = "Szkaradek"
        player.nationality = null

        `when`(playerRepository.findById(1L))
            .thenReturn(Optional.of(player))

        val result = playerService.getPlayerById(1L)

        assertEquals("siuhy", result.nickname)
        assertEquals(1L, result.id)
        assertEquals("Kamil", result.firstName)
        assertEquals("Szkaradek", result.lastName)
        assertEquals(null, result.nationality)
    }

    @Test
    fun shouldThrowExceptionWhenPlayerNotFound() {
        `when`(playerRepository.findById(999L))
            .thenReturn(Optional.empty())

        assertThrows(ResourceNotFoundException::class.java) {
            playerService.getPlayerById(999L)
        }
    }
}