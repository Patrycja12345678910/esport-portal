package com.esportportal.service

import com.esportportal.dto.PlayerResponseDto
import com.esportportal.exception.InvalidParameterException
import com.esportportal.exception.ResourceNotFoundException
import com.esportportal.persistence.entity.PlayerEntity
import com.esportportal.persistence.repository.PlayerRepository
import com.esportportal.persistence.repository.TeamRosterRepository
import org.springframework.stereotype.Service
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

@Service
class PlayerService(
    private val playerRepository: PlayerRepository,
    private val teamRosterRepository: TeamRosterRepository
) {
    fun getAllPlayers(teamId: Long?, nickname: String?, nationality: String?, pageable: Pageable): Page<PlayerResponseDto> {
        //walidacja
        if (teamId != null && teamId <= 0) {
            throw InvalidParameterException("Nieprawidłowe Id drużyny: $teamId")
        }
        //mozliwe sortowanie wedlug
        val allowedSortFields = listOf("id", "nickname", "firstName", "lastName", "nationality")

        for (sort in pageable.sort) {
            if (sort.property !in allowedSortFields) {
                throw InvalidParameterException(
                    "Nieprawidłowe pole sortowania: ${sort.property}"
                )
            }
        }

        val players = when {
            teamId != null && nickname != null && nationality != null -> {
                val playerIds = getPlayerIdsByTeam(teamId)

                playerRepository.findAllByIdInAndNicknameContainingIgnoreCaseAndNationalityIgnoreCase(playerIds, nickname, nationality, pageable)

            }

            teamId != null && nickname != null -> {
                val playerIds = getPlayerIdsByTeam(teamId)

                playerRepository.findAllByIdInAndNicknameContainingIgnoreCase(playerIds, nickname, pageable)
            }

            teamId != null && nationality != null -> {
                val playerIds = getPlayerIdsByTeam(teamId)

                playerRepository.findAllByIdInAndNationalityIgnoreCase(playerIds, nationality, pageable)
            }

            nickname != null && nationality != null -> {
                playerRepository.findAllByNicknameContainingIgnoreCaseAndNationalityIgnoreCase(nickname, nationality, pageable)
            }

            teamId != null -> {
                val playerIds = getPlayerIdsByTeam(teamId)

                playerRepository.findAllByIdIn(playerIds, pageable)
            }

            nickname != null -> {
                playerRepository.findAllByNicknameContainingIgnoreCase(nickname, pageable)
            }

            nationality != null -> {
                playerRepository.findAllByNationalityIgnoreCase(nationality, pageable)
            }

            else ->
                playerRepository.findAll(pageable)
        }

        return players.map { player ->
            toDto(player)
        }
    }

        fun getPlayerById(id: Long): PlayerResponseDto {
            val player = playerRepository.findById(id).orElse(null)

            if (player == null) {
                throw ResourceNotFoundException("Nie znaleziono zawodnika o ID: $id")
            }
            return toDto(player)
        }

        private fun toDto(player: PlayerEntity): PlayerResponseDto {
            return PlayerResponseDto(
                id = requireNotNull(player.id),
                nickname = player.nickname,
                firstName = player.firstName,
                lastName = player.lastName,
                nationality = player.nationality,
            )
        }

        //pobiera id wszystkich zawodnikow nalezacych aktualnie do danej druzyny
        private fun getPlayerIdsByTeam(teamId: Long): List<Long> {
            val rosters = teamRosterRepository.findByTeam_IdAndLeftAtIsNull(teamId)

            val playerIds = rosters.mapNotNull { roster ->
                roster.player?.id
            }

            return playerIds
        }

    }

