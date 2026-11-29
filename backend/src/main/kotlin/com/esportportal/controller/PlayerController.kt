package com.esportportal.controller

import com.esportportal.dto.PlayerResponseDto
import com.esportportal.service.PlayerService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.web.PageableDefault
import org.springframework.web.bind.annotation.PathVariable

@RestController
@RequestMapping("/api/v1/players")
class PlayerController(
    private val playerService: PlayerService
) {
    @GetMapping
    fun getAllPlayers(
        @RequestParam(required = false) teamId: Long?,
        @RequestParam(required = false) nickname: String?,
        @RequestParam(required = false) nationality: String?,
        @PageableDefault(size = 20, sort = ["nickname", "id"], direction = Sort.Direction.ASC) pageable: Pageable
    ): Page<PlayerResponseDto> {
        return playerService.getAllPlayers(teamId, nickname, nationality,pageable)
    }

    @GetMapping("/{id}")
    fun getPlayerById(@PathVariable id: Long): PlayerResponseDto {
        return playerService.getPlayerById(id)
    }
}