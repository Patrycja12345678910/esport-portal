package com.esportportal.dto

import java.time.LocalDateTime

data class TournamentResponseDto(
    val id: Long,
    val name: String,
    val startDate: LocalDateTime?,
    val endDate: LocalDateTime?,
    val status: String?,
    val gameSlug: String?,
)