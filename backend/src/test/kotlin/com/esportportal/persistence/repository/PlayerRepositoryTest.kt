package com.esportportal.persistence.repository

import com.esportportal.config.TestcontainersConfig
import com.esportportal.persistence.entity.PlayerEntity
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.autoconfigure.ImportAutoConfiguration
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.flyway.autoconfigure.FlywayAutoConfiguration
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase
import org.springframework.context.annotation.Import
import org.springframework.data.domain.PageRequest
import org.springframework.test.context.ActiveProfiles
import org.junit.jupiter.api.Assertions.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertFalse

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Import(TestcontainersConfig::class)
@ImportAutoConfiguration(FlywayAutoConfiguration::class)
class PlayerRepositoryTest {

    @Autowired
    lateinit var playerRepository: PlayerRepository

    @Test
    fun shouldFindPlayersByNationalityIgnoringCase() {
        val player1 = PlayerEntity()
            player1.nickname = "siuhy"
            player1.externalId = "test-1"
            player1.nationality = "PL"

        val player2 = PlayerEntity()
        player2.nickname = "dycha"
        player2.externalId = "test-2"
        player2.nationality = "PL"

        val player3 = PlayerEntity()
        player3.nickname = "s1mple"
        player3.externalId = "test-3"
        player3.nationality = "UA"

        playerRepository.saveAllAndFlush(listOf(player1, player2, player3))

        val pageable = PageRequest.of(0, 20)

        val result = playerRepository.findAllByNationalityIgnoreCase("pl", pageable)

        assertEquals(2L, result.totalElements)

        val nicknames = result.content.map { it.nickname }

        assertTrue(nicknames.contains("siuhy"))
        assertTrue(nicknames.contains("dycha"))
        assertFalse(nicknames.contains("s1mple"))

    }

    @Test
    fun shouldFindPlayersByNicknameAndNationality() {

        val player1 = PlayerEntity()
        player1.nickname = "siuhy"
        player1.externalId = "test-1"
        player1.nationality = "PL"

        val player2 = PlayerEntity()
        player2.nickname = "dycha"
        player2.externalId = "test-2"
        player2.nationality = "PL"

        val player3 = PlayerEntity()
        player3.nickname = "siuhyJnior"
        player3.externalId = "test-3"
        player3.nationality = "DE"

        playerRepository.saveAllAndFlush(listOf(player1, player2, player3))

        val pageable = PageRequest.of(0, 20)

        val result = playerRepository.findAllByNicknameContainingIgnoreCaseAndNationalityIgnoreCase("SIU","pl" ,pageable)

        assertEquals(1L, result.totalElements)
        assertEquals("siuhy", result.content[0].nickname)
        assertEquals("PL", result.content[0].nationality)

    }
}