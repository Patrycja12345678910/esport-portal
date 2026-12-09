package com.esportportal.analytics

import com.esportportal.dto.EloEvaluationResponseDto
import com.esportportal.exception.InvalidParameterException
import com.esportportal.persistence.repository.MatchRepository
import org.springframework.stereotype.Service

@Service
class EloEvaluationService(
    private val matchRepository: MatchRepository,
    private val eloRankingService: EloRankingService

) {
    private val eloCalculator = EloCalculator()

    fun evaluate(game: String): EloEvaluationResponseDto {
        if (game !in listOf("cs2", "lol")) {
            throw InvalidParameterException("Nieobsługiwana gra $game")
        }
        val finishedMatches =
            matchRepository.findByDeletedAtIsNullAndTournamentGameSlugAndStatusAndScheduledAtIsNotNullOrderByScheduledAtAscIdAsc(
                game,
                "finished"
            )

        val validMatches = finishedMatches.filter { match ->
            match.homeTeam?.id != null && match.awayTeam?.id != null && match.homeScore != null && match.awayScore != null && match.homeScore != match.awayScore
        }
        //liczba wszystkich poprawnych meczów
        val totalMatches = validMatches.size
        //liczba meczów stanowiących 80% zbioru
        val trainingSize = (totalMatches * 0.8).toInt()
        //lista meczów treningowych
        val trainingMatches = validMatches.take(trainingSize)
        //lista pozostałych meczów testowych
        val testMatches = validMatches.drop(trainingSize)

        val ratings = eloRankingService.calculateRanking(trainingMatches).toMutableMap()

        //zliczanie poprawnie przewidzianych zwyciezcow
        var correctPredictions = 0
        //suma błędów przewidywanych prawdopodobieństw
        var brierSum = 0.0

        testMatches.forEach { match ->
            val homeId = requireNotNull(match.homeTeam?.id)
            val awayId = requireNotNull(match.awayTeam?.id)
            val homeScore = requireNotNull(match.homeScore)
            val awayScore = requireNotNull(match.awayScore)

            //jeśli drużyna wcześniej nie występowała, otrzyma początkowe 1500pkt elo
            val homeRating = ratings.getOrPut(homeId) { 1500.0 }
            val awayRating = ratings.getOrPut(awayId) { 1500.0 }

            //prawdopodobieństwo zwycięstwa gospodarzy
            val expectedScore =
                eloCalculator.calculateExpectedScore(teamRating = homeRating, opponentRating = awayRating)

            //przewidywanie algorytmu
            val predictedHomeWin = expectedScore >= 0.5

            //rzeczywisty wynik meczu
            val actualHomeWin = homeScore > awayScore

            if (predictedHomeWin == actualHomeWin) {
                correctPredictions++
            }

            val actualScore = if (actualHomeWin) 1.0 else 0.0

            val error = expectedScore - actualScore

            brierSum += error * error

            val kFactor = eloCalculator.calculateKFactor(match.stage?.tier)
            val newRatings = eloCalculator.calculateMatchRatings(homeRating, awayRating, actualHomeWin, kFactor)

            ratings[homeId] = newRatings.first
            ratings[awayId] = newRatings.second

        }
        val accuracy = if (testMatches.isEmpty()) {
            0.0
        } else {
        (correctPredictions.toDouble() / testMatches.size) * 100

    }

        val brierScore = if (testMatches.isEmpty()) {
            0.0
        } else {
            brierSum / testMatches.size
        }

        return EloEvaluationResponseDto(
            game = game,
            totalMatches = totalMatches,
            trainingMatches = trainingMatches.size,
            testMatches = testMatches.size,
            correctPredictions = correctPredictions,
            accuracy = accuracy,
            brierScore = brierScore

        )



    }

}