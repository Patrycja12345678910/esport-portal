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


@RestController
@RequestMapping("/api/v1/tournaments")
class TournamentController(
    private val tournamentService: TournamentService
) {
    @GetMapping
    fun getAllTournaments(
        @RequestParam(required = false) game: String?,
        @RequestParam(required = false) name: String?,
        @RequestParam(required = false) status: String?,
        @PageableDefault(size = 20, sort = ["startDate", "id"], direction = Sort.Direction.DESC) pageable: Pageable

    ): Page<TournamentResponseDto> {
        return tournamentService.getAllTournaments(game, name, status, pageable)
    }

    @GetMapping("/{id}")
    fun getTournamentById(@PathVariable id: Long): TournamentResponseDto {
        return tournamentService.getTournamentById(id)
    }
}