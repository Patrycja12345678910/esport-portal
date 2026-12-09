package com.esportportal.analytics

import com.esportportal.persistence.entity.MatchEntity
import com.esportportal.persistence.entity.TeamEntity
import java.time.LocalDateTime
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals

class EloRankingServiceTest {

    private val eloRankingService = EloRankingService()

    @Test
    fun shouldCalculateRankingHistoryCorrectly() {

        val team1 = TeamEntity(id = 1L, name = "Team A")
        val team2 = TeamEntity(id = 2L, name = "Team B")

        val match1 = MatchEntity()
        match1.id = 1L
        match1.homeTeam = team1
        match1.awayTeam = team2
        match1.homeScore = 2
        match1.awayScore = 0
        match1.status = "finished"
        match1.scheduledAt = LocalDateTime.of(2026, 12, 1, 12, 0)

        val match2 = MatchEntity()
        match2.id = 2L
        match2.homeTeam = team1
        match2.awayTeam = team2
        match2.homeScore = 2
        match2.awayScore = 1
        match2.status = "finished"
        match2.scheduledAt = LocalDateTime.of(2026, 12, 2, 12, 0)

        val result = eloRankingService.calculateRankingHistory(listOf(match1, match2), 1L)

        assertEquals(2, result.size)
        assertEquals(1L, result[0].matchId)
        assertEquals(2L, result[1].matchId)
        assertEquals(1516.0, result[0].rating, 0.01)
        assertEquals(1530.53, result[1].rating, 0.01)
        assertEquals(1, result[0].position)
        assertEquals(1, result[1].position)



    }
}