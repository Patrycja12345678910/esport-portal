package com.esportportal.controller

import com.esportportal.dto.RankingResponseDto
import com.esportportal.service.RankingService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController


@RestController
@RequestMapping("/api/v1/rankings")
class RankingController(
    private val rankingService: RankingService
) {
    @GetMapping
    fun getRankings(
        @RequestParam game: String,
    ): List<RankingResponseDto> {
        return rankingService.getRankings(game)
    }


}