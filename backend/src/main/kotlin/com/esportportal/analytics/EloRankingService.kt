package com.esportportal.analytics

import com.esportportal.dto.RankingResponseDto
import org.springframework.stereotype.Service
import com.esportportal.persistence.entity.MatchEntity
import com.esportportal.dto.RankingHistoryResponseDto

@Service
class EloRankingService {
    private val eloCalculator = EloCalculator()

    fun calculateRanking(finishedMatches: List<MatchEntity>, onMatchProcessed: ((MatchEntity, Map<Long, Double>) -> Unit)? = null): Map<Long, Double> {

        val ratings = mutableMapOf<Long, Double>()

        finishedMatches.forEach { match ->
            val homeId = match.homeTeam?.id
            val awayId = match.awayTeam?.id

            if (homeId == null || awayId == null) {
                return@forEach
            }


            val homeScore = match.homeScore
            val awayScore = match.awayScore

            if(homeScore == null || awayScore == null || homeScore == awayScore) {
                return@forEach

            }


            val homeWon = homeScore > awayScore
            val homeRatings = ratings.getOrPut(homeId) { 1500.0 }
            val awayRatings = ratings.getOrPut(awayId) { 1500.0 }
            val kFactor = eloCalculator.calculateKFactor(match.stage?.tier)
            val newRatings = eloCalculator.calculateMatchRatings(homeRatings, awayRatings, homeWon, kFactor)

            ratings[homeId] = newRatings.first
            ratings[awayId] = newRatings.second
            onMatchProcessed?.invoke(match, ratings)


        }
        return ratings

    }

    fun calculateRankingHistory(finishedMatches: List<MatchEntity>, teamId: Long): List<RankingHistoryResponseDto> {

        val history = mutableListOf<RankingHistoryResponseDto>()
        calculateRanking(finishedMatches) { match, ratings ->
            val teamRating = ratings[teamId] ?: return@calculateRanking

            val position = ratings.entries.count { entry ->
                entry.value > teamRating || (entry.value == teamRating && entry.key < teamId)} + 1

            history.add(
                RankingHistoryResponseDto(
                    matchId = match.id ?: return@calculateRanking,
                    date = match.scheduledAt ?: return@calculateRanking,
                    rating = teamRating,
                    position = position
                )
            )

        }

        return history
    }
}

