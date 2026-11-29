package com.esportportal.dto

data class CompareResponseDto(
    val team1: RankingResponseDto,
    val team2: RankingResponseDto,
    val headToHeadMatches: Int,
    val team1Wins: Int,
    val team2Wins: Int,
)