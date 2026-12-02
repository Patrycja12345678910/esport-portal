package com.esportportal.persistence.repository

import com.esportportal.persistence.entity.TournamentEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Page

interface TournamentRepository : JpaRepository<TournamentEntity, Long>
{
    fun findByExternalId(externalId: String): TournamentEntity?

    fun findAllByGameSlug(game: String, pageable: Pageable): Page<TournamentEntity>

    fun findAllByNameContainingIgnoreCase(name: String, pageable: Pageable): Page<TournamentEntity>

    fun findAllByStatus(status: String, pageable: Pageable): Page<TournamentEntity>

    fun findAllByGameSlugAndNameContainingIgnoreCase(game: String, name: String, pageable: Pageable): Page<TournamentEntity>

    fun findAllByGameSlugAndStatus(game: String, status: String, pageable: Pageable): Page<TournamentEntity>

    fun findAllByNameContainingIgnoreCaseAndStatus(name: String, status: String, pageable: Pageable): Page<TournamentEntity>

    fun findAllByGameSlugAndNameContainingIgnoreCaseAndStatus(game: String, name: String,status: String, pageable: Pageable): Page<TournamentEntity>


}
