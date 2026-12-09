package com.esportportal.analytics

import com.esportportal.dto.TeamFormResponseDto
import com.esportportal.exception.InvalidParameterException
import com.esportportal.persistence.entity.MatchEntity
import com.esportportal.persistence.repository.MatchRepository
import org.springframework.stereotype.Service

@Service
class TeamFormService(
    private val matchRepository: MatchRepository
) {
    fun getTeamForm(game: String, teamId: Long, limit: Int): TeamFormResponseDto {

        if (game !in listOf("cs2", "lol") || limit !in 1..100) {
            throw InvalidParameterException("Nieprawidłowy parametr")
        }
        val endMatches =
            matchRepository.findByDeletedAtIsNullAndTournamentGameSlugAndStatusAndScheduledAtIsNotNullOrderByScheduledAtAscIdAsc(
                game,
                "finished"
            )
        //mecze wybranej druzyny
        val teamMatches = endMatches.filter { match ->
            match.homeTeam?.id == teamId || match.awayTeam?.id == teamId
        }
        //mecze wybranej drużyny z kompletnymi wynikami, bez remisow
        val validMatches = teamMatches.filter { match ->
            match.homeTeam?.id != null && match.awayTeam?.id != null && match.homeScore != null && match.awayScore != null && match.homeScore != match.awayScore
        }
        //validMatches jest posortowana od najstarszego do najnowszego, wiec zamieniam kolejność
        val sortedMatches = validMatches.reversed()
        val recentMatches = sortedMatches.take(limit)
        val recentResults = recentMatches.map { match ->
            getMatchResult(match, teamId)
        }
        val matchesPlayed = recentResults.size
        val wins = recentResults.count { result ->
            result == "W"
        }
        val losses = recentResults.count { result ->
            result == "L"
        }
        val winRate = if (matchesPlayed == 0) {
            0f
        } else {

            (wins.toFloat() / matchesPlayed) * 100f
        }
        val allResults = sortedMatches.map { match ->
            getMatchResult(match, teamId)
        }
        val lastResult = allResults.firstOrNull()

        val streakType = when(lastResult) {
             "W" -> "WIN"
             "L" -> "LOSS"
            else -> null

        }
        val streakLength = allResults.takeWhile { result ->
            result == lastResult }.size
        return TeamFormResponseDto(
            teamId = teamId,
            matchesPlayed = matchesPlayed,
            wins = wins,
            losses = losses,
            winRate = winRate,
            recentResults = recentResults,
            streakType = streakType,
            streakLength = streakLength
        )

    }

    private fun getMatchResult(match: MatchEntity, teamId: Long): String {
        val homeId = match.homeTeam?.id
        val homeScore = requireNotNull(match.homeScore)
        val awayScore = requireNotNull(match.awayScore)

        if(homeId == teamId) {
            if(homeScore > awayScore) {
                return "W"
            } else {
                return "L"
            }
        } else {
            if(awayScore > homeScore) {
                return "W"
            } else {
                return "L"
            }
        }

    }

}