package com.esportportal.service

import com.esportportal.dto.TournamentResponseDto
import com.esportportal.exception.InvalidParameterException
import com.esportportal.exception.ResourceNotFoundException
import com.esportportal.persistence.entity.TournamentEntity
import com.esportportal.persistence.repository.TournamentRepository
import org.springframework.stereotype.Service
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable


@Service
class TournamentService(
    private val tournamentRepository: TournamentRepository
) {
    fun getAllTournaments(game: String?, name: String?, status: String?, pageable: Pageable ): Page<TournamentResponseDto> {
        if (game != null && game !in listOf("cs2", "lol")) {
            throw InvalidParameterException("Nieobsługiwana gra: $game")
        }
        //mozliwe sortowanie wedlug
        val allowedSortFields = listOf("id", "name", "startDate", "endDate", "status")

        for (sort in pageable.sort) {
            if (sort.property !in allowedSortFields) {
                throw InvalidParameterException(
                    "Nieprawidłowe pole sortowania: ${sort.property}"
                )
            }
        }

        val tournaments = when {
            game != null && name != null && status != null ->
                tournamentRepository.findAllByGameSlugAndNameContainingIgnoreCaseAndStatus(game, name, status, pageable)

            name != null && status != null ->
                tournamentRepository.findAllByNameContainingIgnoreCaseAndStatus(name, status, pageable)

            game != null && status != null ->
                tournamentRepository.findAllByGameSlugAndStatus(game, status, pageable)

            game != null && name != null ->
                tournamentRepository.findAllByGameSlugAndNameContainingIgnoreCase(game, name, pageable)

            status != null ->
                tournamentRepository.findAllByStatus(status, pageable)

            name != null ->
                tournamentRepository.findAllByNameContainingIgnoreCase(name, pageable)

            game != null ->
                tournamentRepository.findAllByGameSlug(game, pageable)

            else ->
                tournamentRepository.findAll(pageable)
        }

        return tournaments.map {tournament ->
            toDto(tournament)
        }
    }

    fun getTournamentById(id: Long): TournamentResponseDto {
        val tournament = tournamentRepository.findById(id).orElse(null)

        if (tournament == null) {
            throw ResourceNotFoundException("Nie znaleziono turnieju o ID $id")
        }
        return  toDto(tournament)
    }

    private fun toDto(tournament: TournamentEntity): TournamentResponseDto {
        return TournamentResponseDto(
            id = requireNotNull(tournament.id),
            name = tournament.name,
            startDate = tournament.startDate,
            endDate = tournament.endDate,
            status = tournament.status,
            gameSlug = tournament.game?.slug,
        )
    }
}