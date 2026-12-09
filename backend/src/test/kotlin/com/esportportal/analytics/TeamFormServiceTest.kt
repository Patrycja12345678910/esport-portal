package com.esportportal.analytics

import com.esportportal.persistence.entity.MatchEntity
import com.esportportal.persistence.entity.TeamEntity
import com.esportportal.persistence.repository.MatchRepository
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import java.time.LocalDateTime

class TeamFormServiceTest {

    private val matchRepository = mock(MatchRepository::class.java)
    private val teamFormService = TeamFormService(matchRepository)

    @Test
    fun shouldCalculateTeamFormCorrectly() {
        val team1 = TeamEntity(id = 1L, name = "Team A")
        val team2 = TeamEntity(id = 2L, name = "Team B")

        val match1 = MatchEntity()
        match1.id = 1L
        match1.homeTeam = team1
        match1.awayTeam = team2
        match1.homeScore = 0
        match1.awayScore = 2
        match1.status = "finished"
        match1.scheduledAt = LocalDateTime.of(2026, 12, 1, 12, 0)

        val match2 = MatchEntity()
        match2.id = 2L
        match2.homeTeam = team2
        match2.awayTeam = team1
        match2.homeScore = 0
        match2.awayScore = 2
        match2.status = "finished"
        match2.scheduledAt = LocalDateTime.of(2026, 12, 2, 12, 0)

        val match3 = MatchEntity()
        match3.id = 3L
        match3.homeTeam = team1
        match3.awayTeam = team2
        match3.homeScore = 2
        match3.awayScore = 0
        match3.status = "finished"
        match3.scheduledAt = LocalDateTime.of(2026, 12, 3, 12, 0)

        `when`(matchRepository.findByDeletedAtIsNullAndTournamentGameSlugAndStatusAndScheduledAtIsNotNullOrderByScheduledAtAscIdAsc("cs2", "finished"))
            .thenReturn(listOf(match1, match2, match3))

        val result = teamFormService.getTeamForm("cs2", 1L, 3)

        assertEquals(1L, result.teamId)
        assertEquals(3, result.matchesPlayed)
        assertEquals(2, result.wins)
        assertEquals(1, result.losses)
        assertEquals(66.67f, result.winRate, 0.01f)
        assertEquals(listOf("W", "W", "L"), result.recentResults)
        assertEquals("WIN", result.streakType)
        assertEquals(2, result.streakLength)

    }
}
