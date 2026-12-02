package com.esportportal.integration.pandascore

import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import com.esportportal.config.TestcontainersConfig
import org.springframework.context.annotation.Import

@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainersConfig::class)
class PandaScoreSyncServiceTest {
}