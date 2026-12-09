package com.esportportal.service
import com.esportportal.exception.InvalidParameterException
import com.esportportal.persistence.repository.MatchRepository
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import com.esportportal.exception.ResourceNotFoundException
import org.mockito.Mockito.`when`
import com.esportportal.dto.RankingResponseDto
import com.esportportal.persistence.entity.MatchEntity
import com.esportportal.persistence.entity.TeamEntity
import org.junit.jupiter.api.Assertions.assertEquals
import com.esportportal.analytics.TeamFormService
import java.time.LocalDateTime
import org.junit.jupiter.api.Assertions.assertTrue


class CompareServiceTest {

    private val rankingService = mock(RankingService::class.java)
    private val matchRepository = mock(MatchRepository::class.java)
    private val teamFormService = TeamFormService(matchRepository)
    private val compareService = CompareService(rankingService, matchRepository, teamFormService)



    @Test
    fun shouldThrowExceptionForBadGame() {
        assertThrows(InvalidParameterException::class.java) {
            compareService.compareTeam("valorant", 1L, 2L)
        }
    }

    @Test
    fun shouldThrowExceptionForInvalidTeamId() {
        assertThrows(InvalidParameterException::class.java) {
            compareService.compareTeam("cs2", -1L, 2L)
        }
    }

    @Test
    fun shouldThrowExceptionWhenComparingSameTeam() {
        assertThrows(InvalidParameterException::class.java) {
            compareService.compareTeam("cs2", 1L, 1L)
        }
    }

    @Test
    fun shouldThrowExceptionWhenTeamNotFound() {
        `when` (rankingService.getRankings("cs2"))
            .thenReturn(emptyList())

        assertThrows(ResourceNotFoundException::class.java) {
            compareService.compareTeam("cs2", 1L, 2L)
        }

    }

    @Test
    fun shouldCompareTeamsCorrectly() {
        val team1 = RankingResponseDto(position = 1, teamId = 1L, teamName = "NAVI", matchesPlayed = 4, wins = 3, losses = 1, winRate = 75f, rating = 1530.0)
        val team2 = RankingResponseDto(position = 2, teamId = 2L, teamName = "G2", matchesPlayed = 4, wins = 1, losses = 3, winRate = 25f, rating = 1470.0)
        `when`(rankingService.getRankings("cs2")).thenReturn(listOf(team1, team2))

        val navi = TeamEntity(id = 1L, name = "NAVI")
        val g2 = TeamEntity(id = 2L, name = "G2")
        val faze = TeamEntity(id = 3L, name = "FAZe")

        val match1 = MatchEntity()
        match1.id = 1L
        match1.homeTeam = navi
        match1.awayTeam = g2
        match1.homeScore = 2
        match1.awayScore = 0
        match1.status = "finished"
        match1.scheduledAt = LocalDateTime.of(2026, 11, 10, 18, 0)

        val match2 = MatchEntity()
        match2.id = 2L
        match2.homeTeam = g2
        match2.awayTeam = navi
        match2.homeScore = 2
        match2.awayScore = 1
        match2.status = "finished"
        match2.scheduledAt = LocalDateTime.of(2026, 11, 12, 18, 0)

        val match3 = MatchEntity()
        match3.id = 3L
        match3.homeTeam = navi
        match3.awayTeam = faze
        match3.homeScore = 2
        match3.awayScore = 0
        match3.status = "finished"
        match3.scheduledAt = LocalDateTime.of(2026, 11, 14, 18, 0)

        `when`(matchRepository.findByDeletedAtIsNullAndTournamentGameSlugAndStatusAndScheduledAtIsNotNullOrderByScheduledAtAscIdAsc("cs2","finished"))
            .thenReturn(listOf(match1, match2, match3))

        val result = compareService.compareTeam("cs2", 1L, 2L)

       // Bezpośrednie spotkania
        assertEquals(2, result.headToHeadMatches)
        assertEquals(1, result.team1Wins)
        assertEquals(1, result.team2Wins)
        assertEquals(0, result.draws)
        assertEquals(2, result.headToHeadHistory.size)
        assertEquals(50f, result.team1HeadToHeadWinRate)
        assertEquals(50f, result.team2HeadToHeadWinRate)
        assertEquals(2L, result.headToHeadHistory[0].matchId)
        assertEquals(1L, result.headToHeadHistory[1].matchId)


       // Statystyki NAVI
        assertEquals(1L, result.team1.teamId)
        assertEquals("NAVI", result.team1.teamName)
        assertEquals(1, result.team1.position)
        assertEquals(4, result.team1.matchesPlayed)
        assertEquals(3, result.team1.wins)
        assertEquals(1, result.team1.losses)
        assertEquals(75f, result.team1.winRate)
        assertEquals(3, result.team1Form.matchesPlayed)
        assertEquals(2, result.team1Form.wins)
        assertEquals(1, result.team1Form.losses)
        assertEquals(66.67f, result.team1Form.winRate, 0.01f)
        assertEquals("WIN", result.team1Form.streakType)
        assertEquals(1, result.team1Form.streakLength)

        // Statystyki G2
        assertEquals(2L, result.team2.teamId)
        assertEquals("G2", result.team2.teamName)
        assertEquals(2, result.team2.position)
        assertEquals(4, result.team2.matchesPlayed)
        assertEquals(1, result.team2.wins)
        assertEquals(3, result.team2.losses)
        assertEquals(25f, result.team2.winRate)
        assertEquals(2, result.team2Form.matchesPlayed)
        assertEquals(1, result.team2Form.wins)
        assertEquals(1, result.team2Form.losses)
        assertEquals(50.0f, result.team2Form.winRate, 0.01f)
        assertEquals("WIN", result.team2Form.streakType)
        assertEquals(1, result.team2Form.streakLength)


    }

    @Test
    fun shouldReturnZeroWhenNoHeadToHeadMatches() {
        val team1 = RankingResponseDto(position = 1, teamId = 1L, teamName = "NAVI", matchesPlayed = 4, wins = 3, losses = 1, winRate = 75f, rating = 1530.0)
        val team2 = RankingResponseDto(position = 2, teamId = 2L, teamName = "G2", matchesPlayed = 4, wins = 1, losses = 3, winRate = 25f, rating = 1470.0)
        `when`(rankingService.getRankings("cs2")).thenReturn(listOf(team1, team2))

        `when`(matchRepository.findByDeletedAtIsNullAndTournamentGameSlugAndStatusAndScheduledAtIsNotNullOrderByScheduledAtAscIdAsc("cs2", "finished"))
            .thenReturn(emptyList())

        val result = compareService.compareTeam("cs2", 1L, 2L)

        assertEquals(0, result.headToHeadMatches)
        assertEquals(0, result.team1Wins)
        assertEquals(0, result.team2Wins)
        assertEquals(0, result.draws)
        assertEquals(0f, result.team1HeadToHeadWinRate)
        assertEquals(0f, result.team2HeadToHeadWinRate)
        assertTrue(result.headToHeadHistory.isEmpty())
    }

}