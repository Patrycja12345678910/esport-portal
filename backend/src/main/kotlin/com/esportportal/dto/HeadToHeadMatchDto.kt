package com.esportportal.dto

import java.time.LocalDateTime

data class HeadToHeadMatchDto(
    val matchId: Long,
    val date: LocalDateTime,
    val homeTeamName: String,
    val awayTeamName: String,
    val homeScore: Int,
    val awayScore: Int,
)