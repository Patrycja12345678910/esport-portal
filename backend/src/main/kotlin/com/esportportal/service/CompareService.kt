package com.esportportal.service

import com.esportportal.analytics.TeamFormService
import com.esportportal.dto.CompareResponseDto
import com.esportportal.dto.HeadToHeadMatchDto
import com.esportportal.exception.InvalidParameterException
import com.esportportal.exception.ResourceNotFoundException
import com.esportportal.persistence.repository.MatchRepository
import org.springframework.stereotype.Service


@Service
class CompareService(
    private val rankingService: RankingService,
    private val matchRepository: MatchRepository,
    private val teamFormService: TeamFormService
) {
    fun compareTeam(game: String, team1Id: Long, team2Id: Long): CompareResponseDto {


        if(game !in listOf("cs2", "lol")) {
            throw InvalidParameterException("Nieobsługiwana gra $game")
        }


        if(team1Id <= 0 || team2Id <= 0 ) {
            throw InvalidParameterException("Identyfikatory drużyn muszą być większe od zera")
        }

        if(team1Id == team2Id) {
            throw InvalidParameterException("Nie można porównywać drużyny z samą sobą")
        }

        val rankings = rankingService.getRankings(game)

        val team1 = rankings.find { ranking ->
            ranking.teamId == team1Id
        }
        if(team1 == null) {
           throw ResourceNotFoundException("Nie znaleziono drużyny o ID $team1Id w rankingu gry $game")
        }

        val team2 = rankings.find { ranking ->
            ranking.teamId == team2Id
        }
        if(team2 == null) {
            throw ResourceNotFoundException("Nie znaleziono drużyny o ID $team2Id w rankingu gry $game")
        }

        val matches = matchRepository
            .findByDeletedAtIsNullAndTournamentGameSlugAndStatusAndScheduledAtIsNotNullOrderByScheduledAtAscIdAsc(game, "finished")
            .reversed()

        var headToHeadMatches = 0
        var team1Wins = 0
        var team2Wins = 0
        var draws = 0
        val headToHeadHistory = mutableListOf<HeadToHeadMatchDto>()

        for (match in matches) {
            val homeId = match.homeTeam?.id
            val awayId = match.awayTeam?.id
            val homeScore = match.homeScore
            val awayScore = match.awayScore

            if (homeId == null || awayId == null ||
                homeScore == null || awayScore == null
            ) {
                continue
            }

            if ((homeId == team1Id && awayId == team2Id) ||
                (homeId == team2Id && awayId == team1Id)
            ) {

                headToHeadMatches++
                headToHeadHistory.add(
                    HeadToHeadMatchDto(
                        requireNotNull(match.id),
                        requireNotNull(match.scheduledAt),
                        requireNotNull(match.homeTeam?.name),
                        requireNotNull(match.awayTeam?.name),
                        homeScore,
                        awayScore,
                    )
                )

                if (homeScore > awayScore) {
                    if (homeId == team1Id) {
                        team1Wins++
                    } else {
                        team2Wins++
                    }
                } else if (awayScore > homeScore) {
                    if (awayId == team1Id) {
                        team1Wins++
                    } else {
                        team2Wins++
                    }
                } else  {
                    draws++
                }
            }
        }
        val team1HeadToHeadWinRate = if (headToHeadMatches == 0) {
            0f
        } else {
            team1Wins.toFloat() / headToHeadMatches * 100f
        }

        val team2HeadToHeadWinRate = if (headToHeadMatches == 0) {
            0f
        } else {
            team2Wins.toFloat() / headToHeadMatches * 100f
        }

        val team1Form = teamFormService.getTeamForm(game, team1Id, 5)
        val team2Form = teamFormService.getTeamForm(game, team2Id, 5)



        return CompareResponseDto(
            team1 = team1,
            team2 = team2,
            headToHeadMatches = headToHeadMatches,
            team1Wins = team1Wins,
            team2Wins = team2Wins,
            headToHeadHistory = headToHeadHistory,
            draws = draws,
            team1HeadToHeadWinRate = team1HeadToHeadWinRate,
            team2HeadToHeadWinRate = team2HeadToHeadWinRate,
            team1Form = team1Form,
            team2Form = team2Form,
        )
    }
}