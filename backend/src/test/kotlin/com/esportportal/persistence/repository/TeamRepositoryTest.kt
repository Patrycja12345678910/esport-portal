package com.esportportal.persistence.repository
import com.esportportal.persistence.entity.TeamEntity
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase
import org.springframework.boot.autoconfigure.ImportAutoConfiguration
import org.springframework.boot.flyway.autoconfigure.FlywayAutoConfiguration
import org.springframework.test.context.ActiveProfiles
import com.esportportal.config.TestcontainersConfig
import org.springframework.context.annotation.Import
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.data.domain.PageRequest
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.test.assertFalse

@DataJpaTest
@ActiveProfiles("test")
@Import(TestcontainersConfig::class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ImportAutoConfiguration(FlywayAutoConfiguration::class)
class TeamRepositoryTest {

    @Autowired
    lateinit var teamRepository: TeamRepository

    @Test
    fun shouldSaveAndFindTeamByExternalId() {
        val team = TeamEntity(
            name = "NAVI",
            externalId = "test-123",
            acronym = "NAVI",
            country = "UA"
        )

        teamRepository.saveAndFlush(team)

        val result = teamRepository.findByExternalId("test-123")

        assertNotNull(result)
        assertEquals("test-123", result.externalId)
        assertEquals("UA", result.country)
        assertEquals("NAVI", result.name)
        assertEquals("NAVI", result.acronym)

    }

    @Test
    fun shouldFindTeamsByNameIgnoringCase() {
        val team1 = TeamEntity(
            name = "NAVI",
            externalId = "test-1",
            acronym = "NAVI",
            country = "UA"
        )
        val team2 = TeamEntity(
            name = "NAVI Junior",
            externalId = "test-2",
            acronym = "NAVI Junior",
            country = "UA"
        )
        val team3 = TeamEntity(
            name = "G2",
            externalId = "test-3",
            acronym = "G2",
            country = "UA"
        )

        teamRepository.saveAllAndFlush(listOf(team1, team2, team3))

        val pageable = PageRequest.of(0, 20)

        val result = teamRepository.findAllByNameContainingIgnoreCase("navi", pageable)

        assertEquals(2L, result.totalElements)

        val names = result.content.map {it.name }

        assertTrue(names.contains("NAVI"))
        assertTrue(names.contains("NAVI Junior"))
        assertFalse(names.contains("G2"))


    }
}