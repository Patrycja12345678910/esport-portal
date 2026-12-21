package com.esportportal.controller

import com.esportportal.analytics.TeamFormService
import com.esportportal.dto.TeamFormResponseDto
import com.esportportal.dto.TeamResponseDto
import com.esportportal.service.TeamService
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.web.PageableDefault
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springdoc.core.annotations.ParameterObject
import io.swagger.v3.oas.annotations.tags.Tag
import io.swagger.v3.oas.annotations.Operation
import com.esportportal.service.MatchService
import com.esportportal.dto.MatchResponseDto

@Tag(name = "Drużyny", description = "Operacje dotyczące drużyn e-sportowych")
@RestController
@RequestMapping("/api/v1/teams")
class TeamController(
    private val teamService: TeamService,
    private val teamFormService: TeamFormService,
    private val matchService: MatchService
) {
    @Operation(summary = "Pobieranie listy drużyn", description = "Zwraca listę drużyn z możliwością filtrowania, sortowania i paginacji")
    @GetMapping
    fun getAllTeams(
        @RequestParam(required = false) game: String?,
        @RequestParam(required = false) name: String?,
        @ParameterObject
        @PageableDefault(size = 20, sort = ["name", "id"], direction = Sort.Direction.ASC) pageable: Pageable
    ): Page<TeamResponseDto> {
        return teamService.getAllTeams(game, name, pageable)
    }

    @Operation(summary = "Pobieranie szczegółów drużyny", description = "Zwraca informacje o drużynie na podstawie jej identyfikatora")
    @GetMapping("/{id}")
    fun getTeamById(@PathVariable id: Long): TeamResponseDto {
        return teamService.getTeamById(id)
    }

    @Operation(
        summary = "Pobieranie formy drużyny", description = "Zwraca statystyki ostatnich N meczów oraz aktualną serię zwycięstw lub porażek")
    @GetMapping("/{id}/form")
    fun getTeamForm(
        @PathVariable id: Long,
        @RequestParam game: String,
        @RequestParam(defaultValue = "5") limit: Int): TeamFormResponseDto {
        return teamFormService.getTeamForm(game,id,limit)
    }

    @Operation(summary = "Pobieranie historii meczów", description = "Zwraca maksymalnie 10 ostatnich zakończonych meczów drużyny w wybranej grze, z ustaloną datą")
    @GetMapping("/{id}/matches")
    fun getTeamMatchHistory(
        @PathVariable id: Long,
        @RequestParam game: String): List<MatchResponseDto> {teamService.getTeamById(id)

        return matchService.getTeamMatchHistory(id, game)
    }
}