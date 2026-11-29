package com.esportportal.service

import com.esportportal.dto.TeamResponseDto
import com.esportportal.exception.InvalidParameterException
import com.esportportal.exception.ResourceNotFoundException
import com.esportportal.persistence.entity.TeamEntity
import com.esportportal.persistence.repository.TeamRepository
import org.springframework.stereotype.Service
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

@Service
class TeamService(
    private val teamRepository: TeamRepository
) {
    fun getAllTeams(game: String?, name: String?, pageable: Pageable): Page<TeamResponseDto> {
        //walidacja
        if (game != null && game !in listOf("cs2", "lol")) {
            throw InvalidParameterException("Nieobsługiwana gra: $game")
        }
        //mozliwe sortowanie wedlug
        val allowedSortFields = listOf("id", "name", "acronym", "country")

        for(sort in pageable.sort) {
            if(sort.property !in allowedSortFields) {
                throw InvalidParameterException(
                    "Nieprawidłowe pole sortowania: ${sort.property}"
                )
            }
        }

        val teams = when {
            game != null && name != null -> {
                val teamIds = getTeamIdsByGame(game)
                teamRepository.findAllByIdInAndNameContainingIgnoreCase(teamIds, name, pageable)
            }


            name != null ->
                teamRepository.findAllByNameContainingIgnoreCase(name, pageable)

            game != null -> {
                val teamIds = getTeamIdsByGame(game)
                teamRepository.findAllByIdIn(teamIds, pageable)
            }

            else ->
                teamRepository.findAll(pageable)

        }

        return teams.map { team ->
            toDto(team)
        }

    }

    fun getTeamById(id: Long): TeamResponseDto {
        val team = teamRepository.findById(id).orElse(null)

        if (team == null) {
            throw ResourceNotFoundException("Nie znaleziono drużyny o ID $id")
        }
        return toDto(team)

    }


    private fun toDto(team: TeamEntity): TeamResponseDto {
        return TeamResponseDto(
            id = requireNotNull(team.id),
            name = team.name,
            acronym = team.acronym,
            country = team.country,
            logoUrl = team.logoUrl,

        )
    }
    // Pobiera id druzyn uczestniczacych w meczach danej gry
    private fun getTeamIdsByGame(game: String): List<Long> {
        val teamsByGame = teamRepository.findByGameSlug(game)

        val teamIds = teamsByGame.mapNotNull { team ->
            team.id
        }
        return teamIds
    }
}