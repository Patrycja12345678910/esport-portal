package com.esportportal.controller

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


@RestController
@RequestMapping("/api/v1/teams")
class TeamController(
    private val teamService: TeamService
) {
    @GetMapping
    fun getAllTeams(
        @RequestParam(required = false) game: String?,
        @RequestParam(required = false) name: String?,
        @PageableDefault(size = 20, sort = ["name", "id"], direction = Sort.Direction.ASC) pageable: Pageable
    ): Page<TeamResponseDto> {
        return teamService.getAllTeams(game, name, pageable)
    }

    @GetMapping("/{id}")
    fun getTeamById(@PathVariable id: Long): TeamResponseDto {
        return teamService.getTeamById(id)
    }
}