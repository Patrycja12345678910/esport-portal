package com.esportportal.analytics

import kotlin.math.pow

class EloCalculator {

    fun calculateExpectedScore(teamRating: Double, opponentRating: Double): Double {
        val exponent = (opponentRating - teamRating) / 400.0
        val power = 10.0.pow(exponent)
        val result = 1.0 / (1.0 + power)

        return result

    }

    fun calculateNewRating(currentRating: Double, expectedScore: Double, actualScore: Double, kFactor: Double): Double {
        val result = currentRating + kFactor * (actualScore - expectedScore)

        return result

    }

    fun calculateMatchRatings(homeRating: Double, awayRating: Double, homeWon: Boolean, kFactor: Double) : Pair<Double, Double> {
        val homeExpectedScore = calculateExpectedScore(homeRating, awayRating)

        val awayExpectedScore = calculateExpectedScore(awayRating, homeRating)

        val homeActualScore = if(homeWon) 1.0 else 0.0
        val awayActualScore = if(homeWon) 0.0 else 1.0

        val newHomeRating = calculateNewRating(homeRating, homeExpectedScore, homeActualScore, kFactor)
        val newAwayRating = calculateNewRating(awayRating, awayExpectedScore, awayActualScore, kFactor)

        return Pair(newHomeRating, newAwayRating)

    }

    fun calculateKFactor(tier: String?): Double {
        return when (tier) {
            "s" -> 48.0
            "a" -> 40.0
            "b" -> 32.0
            "c" -> 24.0
            "d" -> 16.0
            else -> 32.0
        }
    }


}