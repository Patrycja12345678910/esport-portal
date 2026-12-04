package com.esportportal.service

import com.esportportal.analytics.EloRankingService
import com.esportportal.exception.InvalidParameterException
import com.esportportal.persistence.entity.TeamEntity
import com.esportportal.persistence.repository.MatchRepository
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertThrows
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import org.junit.jupiter.api.Assertions.assertTrue
import com.esportportal.persistence.entity.MatchEntity
import org.junit.jupiter.api.Assertions.assertEquals


class RankingServiceTest {

    private val matchRepository = mock(MatchRepository::class.java)
    private val eloRankingService = EloRankingService()
    private val rankingService = RankingService(matchRepository, eloRankingService)

    @Test
    fun shouldThrowEsceptionForBadGame() {
        assertThrows(InvalidParameterException::class.java) {
            rankingService.getRankings("valorant")
        }
    }

    @Test
    fun shouldReturnEmptyRankingWhenNoMatches() {
        `when`(matchRepository.findByDeletedAtIsNullAndTournamentGameSlugAndStatusAndScheduledAtIsNotNullOrderByScheduledAtAscIdAsc("cs2","finished"))
            .thenReturn(emptyList())

        val result = rankingService.getRankings("cs2")

        assertTrue(result.isEmpty())
    }

    @Test
    fun shouldCalculateRankingCorrectly() {
        val homeTeam = TeamEntity(id = 1L, name = "NAVI")
        val awayTeam = TeamEntity(id = 2L, name = "G2")

        val match = MatchEntity()
             match.id = 1L
            match.homeTeam = homeTeam
            match.awayTeam = awayTeam
            match.homeScore = 2
            match.awayScore = 0
            match.status = "finished"
        `when`(matchRepository.findByDeletedAtIsNullAndTournamentGameSlugAndStatusAndScheduledAtIsNotNullOrderByScheduledAtAscIdAsc("cs2","finished"))
            .thenReturn(listOf(match))

            val result = rankingService.getRankings("cs2")

        assertEquals(2, result.size)

        //statystyki NAVI
        assertEquals(1L, result[0].teamId)
        assertEquals("NAVI", result[0].teamName)
        assertEquals(1, result[0].position)
        assertEquals(1, result[0].matchesPlayed)
        assertEquals(1, result[0].wins)
        assertEquals(0, result[0].losses)
        assertEquals(100f, result[0].winRate)
        assertEquals(1516.0, result[0].rating, 0.01)

        //statystyki G2
        assertEquals(2L, result[1].teamId)
        assertEquals("G2", result[1].teamName)
        assertEquals(2, result[1].position)
        assertEquals(1, result[1].matchesPlayed)
        assertEquals(0, result[1].wins)
        assertEquals(1, result[1].losses)
        assertEquals(0f, result[1].winRate)
        assertEquals(1484.0, result[1].rating, 0.01)

    }

    @Test
    fun shouldCalculateRankingForMultipleMatches() {
        val homeTeam = TeamEntity(id = 1L, name = "NAVI")
        val awayTeam = TeamEntity(id = 2L, name = "G2")

        val match1 = MatchEntity()
        match1.id = 1L
        match1.homeTeam = homeTeam
        match1.awayTeam = awayTeam
        match1.homeScore = 2
        match1.awayScore = 0
        match1.status = "finished"

        val match2 = MatchEntity()
        match2.id = 2L
        match2.homeTeam = homeTeam
        match2.awayTeam = awayTeam
        match2.homeScore = 2
        match2.awayScore = 1
        match2.status = "finished"

        val match3 = MatchEntity()
        match3.id = 3L
        match3.homeTeam = homeTeam
        match3.awayTeam = awayTeam
        match3.homeScore = 0
        match3.awayScore = 2
        match3.status = "finished"

        `when`(matchRepository.findByDeletedAtIsNullAndTournamentGameSlugAndStatusAndScheduledAtIsNotNullOrderByScheduledAtAscIdAsc("cs2","finished"))
            .thenReturn(listOf(match1, match2, match3))

        val result = rankingService.getRankings("cs2")

        assertEquals(2, result.size)

        //statystyki NAVI
        assertEquals(1L, result[0].teamId)
        assertEquals("NAVI", result[0].teamName)
        assertEquals(1, result[0].position)
        assertEquals(3, result[0].matchesPlayed)
        assertEquals(2, result[0].wins)
        assertEquals(1, result[0].losses)
        assertEquals(66.67f, result[0].winRate, 0.01f)

        //statystyki G2
        assertEquals(2L, result[1].teamId)
        assertEquals("G2", result[1].teamName)
        assertEquals(2, result[1].position)
        assertEquals(3, result[1].matchesPlayed)
        assertEquals(1, result[1].wins)
        assertEquals(2, result[1].losses)
        assertEquals(33.33f, result[1].winRate, 0.01f)

    }

    @Test
    fun shouldIgnoreMatchesWithIncompleteData() {
        val homeTeam = TeamEntity(id = 1L, name = "NAVI")
        val awayTeam = TeamEntity(id = 2L, name = "G2")

        val match = MatchEntity()
        match.id = 1L
        match.homeTeam = homeTeam
        match.awayTeam = awayTeam
        match.homeScore = null
        match.awayScore = 0
        match.status = "finished"

        `when`(matchRepository.findByDeletedAtIsNullAndTournamentGameSlugAndStatusAndScheduledAtIsNotNullOrderByScheduledAtAscIdAsc("cs2","finished"))
            .thenReturn(listOf(match))

        val result = rankingService.getRankings("cs2")

        assertTrue(result.isEmpty())
    }

    @Test
    fun shouldIgnoreDraws() {
        val homeTeam = TeamEntity(id = 1L, name = "NAVI")
        val awayTeam = TeamEntity(id = 2L, name = "G2")

        val match = MatchEntity()
        match.id = 1L
        match.homeTeam = homeTeam
        match.awayTeam = awayTeam
        match.homeScore = 1
        match.awayScore = 1
        match.status = "finished"

        `when`(matchRepository.findByDeletedAtIsNullAndTournamentGameSlugAndStatusAndScheduledAtIsNotNullOrderByScheduledAtAscIdAsc("cs2","finished"))
            .thenReturn(listOf(match))

        val result = rankingService.getRankings("cs2")

        assertTrue(result.isEmpty())

    }


}