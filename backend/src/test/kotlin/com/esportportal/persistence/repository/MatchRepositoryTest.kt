package com.esportportal.persistence.repository

import com.esportportal.config.TestcontainersConfig
import com.esportportal.persistence.entity.MatchEntity
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.autoconfigure.ImportAutoConfiguration
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.flyway.autoconfigure.FlywayAutoConfiguration
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase
import org.springframework.context.annotation.Import
import org.springframework.test.context.ActiveProfiles
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.springframework.data.domain.PageRequest
import kotlin.test.assertNotNull
import com.esportportal.persistence.entity.TournamentEntity

@DataJpaTest
@ActiveProfiles("test")
@Import(TestcontainersConfig::class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ImportAutoConfiguration(FlywayAutoConfiguration::class)
class MatchRepositoryTest {

    @Autowired
    lateinit var matchRepository: MatchRepository

    @Autowired
    lateinit var gameRepository: GameRepository

    @Autowired
    lateinit var tournamentRepository: TournamentRepository

    @Test
    fun shouldExcludeDeletedMatches() {

        val cs2 = gameRepository.findBySlug("cs2")
        assertNotNull(cs2)

        val tournament = TournamentEntity()
        tournament.name = "IEM Katowice"
        tournament.externalId = "test-tournament-1"
        tournament.game = cs2

        tournamentRepository.saveAndFlush(tournament)

        val match1 = MatchEntity()
        match1.externalId = "test-1"
        match1.status = "finished"
        match1.homeScore = 2
        match1.awayScore = 0
        match1.deletedAt = null
        match1.tournament = tournament

        val match2 = MatchEntity()
        match2.externalId = "test-2"
        match2.status = "finished"
        match2.homeScore = 1
        match2.awayScore = 2
        match2.deletedAt = Instant.now()
        match2.tournament = tournament

        matchRepository.saveAllAndFlush(listOf(match1, match2))
        val pageable = PageRequest.of(0, 20)

        val result = matchRepository.findAllByDeletedAtIsNull(pageable)

        assertEquals(1L, result.totalElements)
        assertEquals("test-1", result.content[0].externalId)
        assertNotNull(matchRepository.findByExternalId("test-2"))
    }

    @Test
    fun shouldFindFinishedMatchesByGame() {

        val cs2 = gameRepository.findBySlug("cs2")
        val lol = gameRepository.findBySlug("lol")

        val tournament1 = TournamentEntity()
        tournament1.name = "IEM Katowice"
        tournament1.externalId = "test-tournament-1"
        tournament1.game = cs2

        val tournament2 = TournamentEntity()
        tournament2.name = "Worlds"
        tournament2.externalId = "test-tournament-2"
        tournament2.game = lol

        tournamentRepository.saveAllAndFlush(listOf(tournament1, tournament2))

        val match1 = MatchEntity()
        match1.externalId = "test-1"
        match1.tournament = tournament1
        match1.status = "finished"
        match1.deletedAt = null

        val match2 = MatchEntity()
        match2.externalId = "test-2"
        match2.tournament = tournament1
        match2.status = "not_started"
        match2.deletedAt = null

        val match3 = MatchEntity()
        match3.externalId = "test-3"
        match3.tournament = tournament2
        match3.status = "finished"
        match3.deletedAt = null

        val match4 = MatchEntity()
        match4.externalId = "test-4"
        match4.tournament = tournament1
        match4.status = "finished"
        match4.deletedAt = Instant.now()

        matchRepository.saveAllAndFlush(listOf(match1, match2, match3, match4))

        val result = matchRepository.findByDeletedAtIsNullAndTournamentGameSlugAndStatus("cs2", "finished")

        assertEquals(1, result.size)
        assertEquals("test-1", result[0].externalId)

        assertNotNull(cs2)
        assertNotNull(lol)


    }
}