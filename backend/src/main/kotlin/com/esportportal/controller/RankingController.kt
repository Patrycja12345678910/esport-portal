package com.esportportal.controller

import com.esportportal.analytics.EloEvaluationService
import com.esportportal.dto.EloEvaluationResponseDto
import com.esportportal.dto.RankingHistoryResponseDto
import com.esportportal.dto.RankingResponseDto
import com.esportportal.service.RankingService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import io.swagger.v3.oas.annotations.tags.Tag
import io.swagger.v3.oas.annotations.Operation

@Tag(name = "Ranking", description = "Operacje dotyczące rankinkingów e-sportowych")
@RestController
@RequestMapping("/api/v1/rankings")
class RankingController(
    private val rankingService: RankingService,
    private val eloEvaluationService: EloEvaluationService
) {
    @Operation(summary = "Pobieranie rankingu drużyn", description = "Zwraca ranking drużyn dla wybranej gry na podstawie procentu wygranych meczów")
    @GetMapping
    fun getRankings(
        @RequestParam game: String,
    ): List<RankingResponseDto> {
        return rankingService.getRankings(game)
    }
    @Operation(
        summary = "Pobieranie historii rankingu drużyny", description = "Zwraca historię punktów Elo oraz pozycji wybranej drużyny w rankingu")
    @GetMapping("/history")
    fun getRankingHistory(
        @RequestParam game: String,
        @RequestParam teamId: Long,
    ): List<RankingHistoryResponseDto> {
        return rankingService.getRankingHistory(game, teamId)
    }

    @Operation(
        summary = "Ewaluacja algorytmu Elo", description = "Ocena skuteczności przewidywania wyników meczów na podstawie rankingu Elo z wykorzystaniem metryk Accuracy i Brier Score"
    )
    @GetMapping("/evaluation")
    fun getEloEvaluation(
        @RequestParam game: String
    ): EloEvaluationResponseDto {
        return eloEvaluationService.evaluate(game)
    }





}