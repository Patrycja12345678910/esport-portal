package com.esportportal.controller

import com.esportportal.dto.TournamentResponseDto
import com.esportportal.service.TournamentService
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.web.PageableDefault
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.bind.annotation.RequestParam
import org.springdoc.core.annotations.ParameterObject
import io.swagger.v3.oas.annotations.tags.Tag
import io.swagger.v3.oas.annotations.Operation

@Tag(name = "Turnieje", description = "Operacje dotyczące turniejów e-sportowych")
@RestController
@RequestMapping("/api/v1/tournaments")
class TournamentController(
    private val tournamentService: TournamentService
) {
    @Operation(summary = "Pobieranie listy turniejów", description = "Zwraca listę turniejów z możliwością filtrowania, sortowania i paginacji")
    @GetMapping
    fun getAllTournaments(
        @RequestParam(required = false) game: String?,
        @RequestParam(required = false) name: String?,
        @RequestParam(required = false) status: String?,
        @ParameterObject
        @PageableDefault(size = 20, sort = ["startDate", "id"], direction = Sort.Direction.DESC) pageable: Pageable

    ): Page<TournamentResponseDto> {
        return tournamentService.getAllTournaments(game, name, status, pageable)
    }

    @Operation(summary = "Pobieranie szczegółów turnieju", description = "Zwraca informacje o turnieju na podstawie jego identyfikatora")
    @GetMapping("/{id}")
    fun getTournamentById(@PathVariable id: Long): TournamentResponseDto {
        return tournamentService.getTournamentById(id)
    }
}