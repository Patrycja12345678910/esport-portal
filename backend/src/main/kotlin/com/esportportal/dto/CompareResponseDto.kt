package com.esportportal.dto

data class CompareResponseDto(
    val team1: RankingResponseDto,
    val team2: RankingResponseDto,
    val headToHeadMatches: Int,
    val team1Wins: Int,
    val team2Wins: Int,
    val headToHeadHistory: List<HeadToHeadMatchDto>,
    val draws: Int,
    val team1HeadToHeadWinRate: Float,
    val team2HeadToHeadWinRate: Float,
    val team1Form: TeamFormResponseDto,
    val team2Form: TeamFormResponseDto,
)