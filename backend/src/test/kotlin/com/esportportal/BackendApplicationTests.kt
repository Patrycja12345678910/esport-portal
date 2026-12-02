package com.esportportal

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.context.annotation.Import
import com.esportportal.config.TestcontainersConfig

@SpringBootTest(properties = [
	"PANDASCORE_API_TOKEN=test-token",
	"cito.api.key=test-key"
])
@ActiveProfiles("test")
@Import(TestcontainersConfig::class)
class BackendApplicationTests {

	@Test
	fun contextLoads() {
	}
}