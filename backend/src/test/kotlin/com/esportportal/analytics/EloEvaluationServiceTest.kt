package com.esportportal.analytics

import com.esportportal.persistence.entity.MatchEntity
import com.esportportal.persistence.repository.MatchRepository
import com.esportportal.persistence.entity.TeamEntity
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import java.time.LocalDateTime
import org.junit.jupiter.api.Assertions.assertTrue

class EloEvaluationServiceTest {

    private val matchRepository = mock(MatchRepository::class.java)
    private val eloRankingService = EloRankingService()

    private val eloEvaluationService = EloEvaluationService(matchRepository, eloRankingService)

    @Test
    fun shouldReturnZeroResultsForEmptyMatchList() {
        `when` (matchRepository.findByDeletedAtIsNullAndTournamentGameSlugAndStatusAndScheduledAtIsNotNullOrderByScheduledAtAscIdAsc("cs2", "finished"))
            .thenReturn(emptyList())

        val result = eloEvaluationService.evaluate("cs2")

        assertEquals("cs2", result.game)
        assertEquals(0, result.totalMatches)
        assertEquals(0, result.trainingMatches)
        assertEquals(0, result.testMatches)
        assertEquals(0, result.correctPredictions)
        assertEquals(0.0, result.accuracy)
        assertEquals(0.0, result.brierScore)

    }

    @Test
    fun shouldEvaluateMatchesCorrectly() {
        val team1 = TeamEntity(id = 1L, name = "team A")
        val team2 = TeamEntity(id = 2L, name = "team B")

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
        match2.awayScore = 0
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

        val match4 = MatchEntity()
        match4.id = 4L
        match4.homeTeam = team1
        match4.awayTeam = team2
        match4.homeScore = 2
        match4.awayScore = 0
        match4.status = "finished"
        match4.scheduledAt = LocalDateTime.of(2026, 12, 4, 12, 0)

        val match5 = MatchEntity()
        match5.id = 5L
        match5.homeTeam = team1
        match5.awayTeam = team2
        match5.homeScore = 2
        match5.awayScore = 0
        match5.status = "finished"
        match5.scheduledAt = LocalDateTime.of(2026, 12, 5, 12, 0)

        `when`(matchRepository.findByDeletedAtIsNullAndTournamentGameSlugAndStatusAndScheduledAtIsNotNullOrderByScheduledAtAscIdAsc("cs2", "finished"))
            .thenReturn(listOf(match1, match2, match3, match4, match5))

        val result = eloEvaluationService.evaluate("cs2")

        assertEquals("cs2", result.game)
        assertEquals(5, result.totalMatches)
        assertEquals(4, result.trainingMatches)
        assertEquals(1, result.testMatches)
        assertEquals(1, result.correctPredictions)
        assertEquals(100.0, result.accuracy)
        assertTrue(result.brierScore < 0.25)

    }

}