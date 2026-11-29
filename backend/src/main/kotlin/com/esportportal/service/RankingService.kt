package com.esportportal.service

import com.esportportal.dto.RankingResponseDto
import com.esportportal.exception.InvalidParameterException
import com.esportportal.persistence.repository.MatchRepository
import org.springframework.stereotype.Service

@Service
class RankingService(
    private val matchRepository: MatchRepository
) {
    fun getRankings(game: String): List<RankingResponseDto> {
        if (game !in listOf("cs2","lol")) {
            throw InvalidParameterException("Nieobsługiwana gra: $game")
        }
        val matches = matchRepository.findByDeletedAtIsNullAndTournamentGameSlugAndStatus(game, "finished")

        val wins = mutableMapOf<Long, Int>()
        val losses = mutableMapOf<Long, Int>()
        val teamNames = mutableMapOf<Long, String>()

        for (match in matches) {
            val homeTeam = match.homeTeam
            val awayTeam = match.awayTeam
            val homeScore = match.homeScore
            val awayScore = match.awayScore

            if(homeTeam == null || awayTeam == null || homeScore == null || awayScore == null) {
                continue
            }

            val homeId = homeTeam.id ?: continue
            val awayId = awayTeam.id ?: continue

            teamNames[homeId] = homeTeam.name
            teamNames[awayId] = awayTeam.name

            if(homeScore > awayScore) {
                wins[homeId] = (wins[homeId] ?: 0) + 1
                losses[awayId] = (losses[awayId] ?: 0) + 1


            } else if(awayScore > homeScore) {
                wins[awayId] = (wins[awayId] ?: 0) + 1
                losses[homeId] = (losses[homeId] ?: 0) + 1

            } else {
                continue
            }

        }

        val rankings = mutableListOf<RankingResponseDto>()

        for (teamId in teamNames.keys) {
            val teamWins = wins[teamId] ?: 0
            val teamLoss = losses[teamId] ?: 0
            val matchesPlayed = teamWins + teamLoss

            if(matchesPlayed == 0) {
                continue
            }
            val winRate = teamWins.toFloat() / matchesPlayed * 100

            rankings.add(
                RankingResponseDto(
                    position = 0,
                    teamId = teamId,
                    teamName = requireNotNull(teamNames[teamId]),
                    matchesPlayed = matchesPlayed,
                    wins = teamWins,
                    losses = teamLoss,
                    winRate = winRate
                )
            )
        }

        val sortedRankings = rankings.sortedByDescending { ranking ->
            ranking.winRate
        }

        return sortedRankings.mapIndexed { index, ranking ->
            ranking.copy(position = index + 1)
        }
    }




}