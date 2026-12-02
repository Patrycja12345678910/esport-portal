package com.esportportal.persistence.repository

import com.esportportal.config.TestcontainersConfig
import com.esportportal.persistence.entity.PlayerEntity
import com.esportportal.persistence.entity.TeamEntity
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.autoconfigure.ImportAutoConfiguration
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.flyway.autoconfigure.FlywayAutoConfiguration
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase
import org.springframework.context.annotation.Import
import org.springframework.test.context.ActiveProfiles
import kotlin.test.Test
import com.esportportal.persistence.entity.TeamRosterEntity
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertNull


@DataJpaTest
@ActiveProfiles("test")
@Import(TestcontainersConfig::class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ImportAutoConfiguration(FlywayAutoConfiguration::class)
class TeamRosterRepositoryTest {

    @Autowired
    lateinit var teamRepository : TeamRepository

    @Autowired
    lateinit var playerRepository : PlayerRepository

    @Autowired
    lateinit var teamRosterRepository: TeamRosterRepository

    @Test
    fun shouldFindOnlyCurrentTeamPlayers() {

        val team = TeamEntity(
            name = "NAVI",
            externalId = "test-team-1"
        )

        val player1 = PlayerEntity()
        player1.nickname = "siuhy"
        player1.externalId = "test-player-1"
        player1.nationality = "PL"

        val player2 = PlayerEntity()
        player2.nickname = "dycha"
        player2.externalId = "test-player-2"
        player2.nationality = "PL"

        teamRepository.saveAndFlush(team)
        playerRepository.saveAllAndFlush(listOf(player1, player2))

        val roster1 = TeamRosterEntity()
        roster1.team = team
        roster1.player = player1
        roster1.leftAt = null

        val roster2 = TeamRosterEntity()
        roster2.team = team
        roster2.player = player2
        roster2.leftAt = LocalDateTime.now()

        teamRosterRepository.saveAllAndFlush(listOf(roster1, roster2))

        val result = teamRosterRepository.findByTeam_IdAndLeftAtIsNull(requireNotNull(team.id))

        assertEquals(1, result.size)
        assertEquals("siuhy", result[0].player?.nickname)
        assertNull(result[0].leftAt)



    }
}