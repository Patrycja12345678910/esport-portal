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


class CompareServiceTest {

    private val rankingService = mock(RankingService::class.java)
    private val matchRepository = mock(MatchRepository::class.java)
    private val compareService = CompareService(rankingService, matchRepository)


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
        val team1 = RankingResponseDto(position = 1, teamId = 1L, teamName = "NAVI", matchesPlayed = 4, wins = 3, losses = 1, winRate = 75f)
        val team2 = RankingResponseDto(position = 2, teamId = 2L, teamName = "G2", matchesPlayed = 4, wins = 1, losses = 3, winRate = 25f)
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

        val match2 = MatchEntity()
        match2.id = 2L
        match2.homeTeam = g2
        match2.awayTeam = navi
        match2.homeScore = 2
        match2.awayScore = 1
        match2.status = "finished"

        val match3 = MatchEntity()
        match3.id = 3L
        match3.homeTeam = navi
        match3.awayTeam = faze
        match3.homeScore = 2
        match3.awayScore = 0
        match3.status = "finished"

        `when`(matchRepository.findByDeletedAtIsNullAndTournamentGameSlugAndStatus("cs2","finished"))
            .thenReturn(listOf(match1, match2, match3))

        val result = compareService.compareTeam("cs2", 1L, 2L)

       // Bezpośrednie spotkania
        assertEquals(2, result.headToHeadMatches)
        assertEquals(1, result.team1Wins)
        assertEquals(1, result.team2Wins)

       // Statystyki NAVI
        assertEquals(1L, result.team1.teamId)
        assertEquals("NAVI", result.team1.teamName)
        assertEquals(1, result.team1.position)
        assertEquals(4, result.team1.matchesPlayed)
        assertEquals(3, result.team1.wins)
        assertEquals(1, result.team1.losses)
        assertEquals(75f, result.team1.winRate)

        // Statystyki G2
        assertEquals(2L, result.team2.teamId)
        assertEquals("G2", result.team2.teamName)
        assertEquals(2, result.team2.position)
        assertEquals(4, result.team2.matchesPlayed)
        assertEquals(1, result.team2.wins)
        assertEquals(3, result.team2.losses)
        assertEquals(25f, result.team2.winRate)

    }

    @Test
    fun shouldReturnZeroWhenNoHeadToHeadMatches() {
        val team1 = RankingResponseDto(position = 1, teamId = 1L, teamName = "NAVI", matchesPlayed = 4, wins = 3, losses = 1, winRate = 75f)
        val team2 = RankingResponseDto(position = 2, teamId = 2L, teamName = "G2", matchesPlayed = 4, wins = 1, losses = 3, winRate = 25f)
        `when`(rankingService.getRankings("cs2")).thenReturn(listOf(team1, team2))

        `when`(matchRepository.findByDeletedAtIsNullAndTournamentGameSlugAndStatus("cs2", "finished"))
            .thenReturn(emptyList())

        val result = compareService.compareTeam("cs2", 1L, 2L)

        assertEquals(0, result.headToHeadMatches)
        assertEquals(0, result.team1Wins)
        assertEquals(0, result.team2Wins)
    }

}