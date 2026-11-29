package com.esportportal.controller

import com.esportportal.dto.CompareResponseDto
import com.esportportal.service.CompareService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.bind.annotation.RequestParam

@RestController
@RequestMapping("/api/v1/compare")
class CompareController(
    private val compareService: CompareService
) {
    @GetMapping
    fun compareTeams(
        @RequestParam game: String,
        @RequestParam team1Id: Long,
        @RequestParam team2Id: Long,
    ): CompareResponseDto {
        return compareService.compareTeam(game, team1Id, team2Id)
    }
}