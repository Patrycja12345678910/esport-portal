package com.esportportal.analytics

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals

class EloCalculatorTest {

    private val eloCalculator = EloCalculator()

    @Test
    fun shouldReturnEqualProbabilityForEqualRatings() {
        val result = eloCalculator.calculateExpectedScore(teamRating = 1500.0, opponentRating = 1500.0)

        assertEquals(0.5, result, 0.0001)
    }

    @Test
    fun shouldReturnHigherProbabilityForHigherRatings() {
        val result = eloCalculator.calculateExpectedScore(teamRating = 1700.0, opponentRating = 1500.0)

        assertEquals(0.7597, result, 0.0001)
    }

    @Test
    fun shouldUpdateRatingsAfterMatch() {
        val result = eloCalculator.calculateMatchRatings(homeRating = 1500.0, awayRating = 1500.0, homeWon = true, kFactor = 32.0)

        assertEquals(1516.0, result.first, 0.0001)
        assertEquals(1484.0, result.second, 0.0001)

    }

    @Test
    fun shouldReturnCorrectKFactorForTournamentTier() {
        assertEquals(48.0, eloCalculator.calculateKFactor("s") )
        assertEquals(40.0, eloCalculator.calculateKFactor("a") )
        assertEquals(32.0, eloCalculator.calculateKFactor("b") )
        assertEquals(24.0, eloCalculator.calculateKFactor("c") )
        assertEquals(16.0, eloCalculator.calculateKFactor("d") )
        assertEquals(32.0, eloCalculator.calculateKFactor(null) )
        assertEquals(32.0, eloCalculator.calculateKFactor("unknown") )
    }
}