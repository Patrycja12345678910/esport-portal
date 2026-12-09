package com.esportportal.dto

data class TeamFormResponseDto(
    val teamId: Long,
    val matchesPlayed: Int,
    val wins: Int,
    val losses: Int,
    val winRate: Float,
    val recentResults: List<String>,
    val streakType: String?,
    val streakLength: Int,
)