package com.esportportal.config

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Bean

@Configuration
class OpenApiConfig {

    @Bean
    fun esportPortalOpenAPI(): OpenAPI {

        return OpenAPI()
            .info(Info()
            .title("Esport Portal API")
                .version("1.0")
            .description("REST API portalu agregującego dane e-sportowe dla Counter-Strike 2 i League of Legends")
            )

    }

}