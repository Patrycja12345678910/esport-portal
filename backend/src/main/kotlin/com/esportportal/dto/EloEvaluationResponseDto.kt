package com.esportportal.dto

data class EloEvaluationResponseDto(
    val game: String,
    val totalMatches: Int,
    val trainingMatches: Int,
    val testMatches: Int,
    val correctPredictions: Int,
    val accuracy: Double,
    val brierScore: Double,
)