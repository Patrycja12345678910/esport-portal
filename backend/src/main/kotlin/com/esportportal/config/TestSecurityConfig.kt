package com.esportportal.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.web.SecurityFilterChain
import org.springframework.http.HttpMethod

@Configuration
@Profile("test")
class TestSecurityConfig {

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .authorizeHttpRequests { auth ->
                auth
                    .requestMatchers("/api/test/pandascore/**").permitAll()
                    .requestMatchers("/api/test/pandascore").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/matches","/api/v1/matches/*","/api/v1/teams","/api/v1/teams/*", "/api/v1/tournaments", "/api/v1/tournaments/*", "/api/v1/players", "/api/v1/players/*", "/api/v1/rankings", "/api/v1/rankings/history","/api/v1/compare", "/api/v1/rankings/evaluation", "/api/v1/teams/*/form", "/api/v1/teams/*/matches", "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs", "/v3/api-docs/**").permitAll()
                    .anyRequest().authenticated()
            }
            .csrf { csrf ->
                csrf.ignoringRequestMatchers(
                    "/api/test/cito/sync",
                    "/api/test/cito/approve",
                    "/api/test/pandascore/**"
                )
            }
            .httpBasic { }
            .formLogin { }

        return http.build()
    }
}