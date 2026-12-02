package com.esportportal.integration.pandascore

import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import com.esportportal.config.TestcontainersConfig
import com.esportportal.integration.pandascore.dto.PandaScoreLeagueDto
import com.esportportal.integration.pandascore.dto.PandaScoreMatchDto
import com.esportportal.integration.pandascore.dto.PandaScoreOpponentDto
import com.esportportal.integration.pandascore.dto.PandaScorePlayerDto
import com.esportportal.integration.pandascore.dto.PandaScoreResultDto
import com.esportportal.integration.pandascore.dto.PandaScoreSerieDto
import com.esportportal.integration.pandascore.dto.PandaScoreTeamDto
import com.esportportal.integration.pandascore.dto.PandaScoreTournamentDto
import com.esportportal.integration.pandascore.dto.PandaScoreVideogameDto
import com.esportportal.persistence.repository.MatchRepository
import com.esportportal.persistence.repository.TeamRepository
import com.esportportal.persistence.repository.TournamentRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Import
import org.springframework.test.context.bean.override.mockito.MockitoBean
import kotlin.test.Test
import org.mockito.Mockito.`when`
import kotlin.test.assertTrue
import org.junit.jupiter.api.Assertions.assertEquals
import java.time.LocalDateTime
import kotlin.test.assertNotNull
import kotlin.test.assertNull


@SpringBootTest(properties = ["cito.api.key=test-key"])
@ActiveProfiles("test")
@Import(TestcontainersConfig::class)
class PandaScoreSyncServiceTest {

    @Autowired
    lateinit var pandaScoreSyncService: PandaScoreSyncService

    @Autowired
    lateinit var matchRepository: MatchRepository

    @Autowired
    lateinit var teamRepository: TeamRepository

    @Autowired
    lateinit var tournamentRepository: TournamentRepository

    @MockitoBean
    lateinit var pandaScoreClient: PandaScoreClient

    @Test
    fun shouldImportNewMatch() {

        val match = createMatch(12345L)

        `when`(pandaScoreClient.pobierzMeczPoId(id = 12345L))
            .thenReturn(match)

        val imported = pandaScoreSyncService.syncSingleMatch(12345L, "cs2")

        assertTrue(imported)

        val savedMatch = matchRepository.findByExternalId("12345")

        assertNotNull(savedMatch)

        assertEquals("12345", savedMatch.externalId)
        assertEquals("finished", savedMatch.status)
        assertEquals(2, savedMatch.homeScore)
        assertEquals(1, savedMatch.awayScore)
        assertEquals("NAVI", savedMatch.homeTeam?.name)
        assertEquals("G2", savedMatch.awayTeam?.name)
        assertEquals("cs2", savedMatch.tournament?.game?.slug)
        assertEquals("IEM Katowice", savedMatch.tournament?.name)
        assertEquals("Playoffs", savedMatch.stage?.name)
        assertEquals(LocalDateTime.of(2026,11,20,15,0), savedMatch.scheduledAt)
        assertNotNull(savedMatch.id)

    }

    private fun createMatch(id: Long): PandaScoreMatchDto {
        val tournament = PandaScoreTournamentDto(
            id = 100L,
            name = "Playoffs"
        )

        val league = PandaScoreLeagueDto(
            id = 200L,
            name = "IEM"
        )

        val serie = PandaScoreSerieDto(
            id = 300L,
            name = "Katowice"
        )

        val videogame = PandaScoreVideogameDto(
            id = 1L,
            name = "Counter-Strike",
            slug = "cs-go"
        )

        val team1 = PandaScoreTeamDto(
            id = 400L,
            name = "NAVI"
        )

        val team2 = PandaScoreTeamDto(
            id = 500L,
            name = "G2"
        )

        val opponents = listOf(
            PandaScoreOpponentDto(opponent = team1),
            PandaScoreOpponentDto(opponent = team2),
        )

        val result = listOf(
            PandaScoreResultDto(teamId = 400L, score = 2),
            PandaScoreResultDto(teamId = 500L, score = 1),
        )

        return PandaScoreMatchDto(id = id, status = "finished", name = "NAVI vs G2", scheduledAt = "2026-11-20T15:00:00Z", tournament = tournament, opponents = opponents, league = league, serie = serie, videogame = videogame, results = result)

    }

    @Test
    fun shouldNotDuplicateMatch() {
        val match = createMatch(12346L)

        `when`(pandaScoreClient.pobierzMeczPoId(id = 12346L))
        .thenReturn(match)

        val countBefore = matchRepository.count()

        val imported = pandaScoreSyncService.syncSingleMatch(12346L, "cs2")

        assertTrue(imported)

        val firstMatch = matchRepository.findByExternalId("12346")
        assertNotNull(firstMatch)

        assertEquals(countBefore + 1, matchRepository.count())

        val imported2 = pandaScoreSyncService.syncSingleMatch(12346L, "cs2")
        assertTrue(imported2)

        val secondMatch = matchRepository.findByExternalId("12346")
        assertNotNull(secondMatch)



        assertEquals(countBefore + 1, matchRepository.count())
        assertEquals(firstMatch.id, secondMatch.id)

    }

    @Test
    fun shouldUpdateExistingMatch() {

        val upcomingMatch = createMatch(12347L).copy(
            status = "not_started",
            results = emptyList()
        )

        val finishedMatch = createMatch(12347L)

        `when`(pandaScoreClient.pobierzMeczPoId(12347L))
            .thenReturn(upcomingMatch)

        val countBefore = matchRepository.count()

        val imported = pandaScoreSyncService.syncSingleMatch(12347L, "cs2")
        assertTrue(imported)

        val firstMatch = matchRepository.findByExternalId("12347")
        assertNotNull(firstMatch)

        assertEquals("not_started", firstMatch.status)
        assertNull(firstMatch.homeScore)
        assertNull(firstMatch.awayScore)

        val originalId = firstMatch.id

        `when`(pandaScoreClient.pobierzMeczPoId(12347L))
        .thenReturn(finishedMatch)

        val imported2 = pandaScoreSyncService.syncSingleMatch(12347L, "cs2")

        assertTrue(imported2)

        val updatedMatch = matchRepository.findByExternalId("12347")
        assertNotNull(updatedMatch)

        assertEquals("finished", updatedMatch.status)
        assertEquals(2, updatedMatch.homeScore)
        assertEquals(1, updatedMatch.awayScore)

        assertEquals(originalId, updatedMatch.id)
        assertEquals(countBefore + 1, matchRepository.count())
    }

    @Test
    fun shouldSoftDeleteMatch() {
        val match = createMatch(12348L)

        `when`(pandaScoreClient.pobierzMeczPoId(12348L))
            .thenReturn(match)

        val imported = pandaScoreSyncService.syncSingleMatch(12348L, "cs2")
        assertTrue(imported)

        val savedMatch = matchRepository.findByExternalId("12348")
        assertNotNull(savedMatch)
        assertNull(savedMatch.deletedAt)

        val countBeforeDelete = matchRepository.count()

        pandaScoreSyncService.markMatchAsDeleted("12348")


        val deletedMatch = matchRepository.findByExternalId("12348")
        assertNotNull(deletedMatch)
        assertNotNull(deletedMatch.deletedAt)

        assertEquals(savedMatch.id, deletedMatch.id)
        assertEquals(countBeforeDelete, matchRepository.count())

        val activeMatch = matchRepository.findByIdAndDeletedAtIsNull(
            requireNotNull(savedMatch.id)
        )
        assertNull(activeMatch)



    }

}