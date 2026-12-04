package com.esportportal.dto

data class RankingResponseDto(
    val position: Int,
    val teamId: Long,
    val teamName: String,
    val matchesPlayed: Int,
    val wins: Int,
    val losses: Int,
    val winRate: Float,
    val rating: Double
)