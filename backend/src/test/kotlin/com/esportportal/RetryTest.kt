package com.esportportal

import org.junit.jupiter.api.Assertions.assertEquals
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.junit.jupiter.api.Test
import org.springframework.test.context.ActiveProfiles
import org.springframework.context.annotation.Import
import com.esportportal.config.TestcontainersConfig

@SpringBootTest(properties = [
    "PANDASCORE_API_TOKEN=test-token",
    "cito.api.key=test-key"
])
@ActiveProfiles("test")
@Import(TestcontainersConfig::class)
class RetryTest(
    @Autowired private val retrySimulator: RetrySimulator
) {

    @Test
    fun testPonawiania() {
        retrySimulator.symulujPobieranie()
        assertEquals(3, retrySimulator.liczbaProb)
    }
}