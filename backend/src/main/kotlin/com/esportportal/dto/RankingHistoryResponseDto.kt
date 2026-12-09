package com.esportportal.dto

import java.time.LocalDateTime

data class RankingHistoryResponseDto(
    val matchId: Long,
    val date: LocalDateTime,
    val rating: Double,
    val position: Int,

)