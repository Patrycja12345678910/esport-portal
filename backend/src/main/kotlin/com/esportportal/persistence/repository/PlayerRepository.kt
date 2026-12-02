package com.esportportal.persistence.repository

import com.esportportal.persistence.entity.PlayerEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Page


interface PlayerRepository : JpaRepository<PlayerEntity, Long> {

    fun findByExternalId(externalId: String): PlayerEntity?

    fun findAllByNicknameContainingIgnoreCase(nickname: String, pageable: Pageable): Page<PlayerEntity>

    fun findAllByNationalityIgnoreCase(nationality: String, pageable: Pageable): Page<PlayerEntity>

    fun findAllByNicknameContainingIgnoreCaseAndNationalityIgnoreCase(nickname: String, nationality: String, pageable: Pageable): Page<PlayerEntity>

    fun findAllByIdIn(ids: Collection<Long>, pageable: Pageable): Page<PlayerEntity>

    fun findAllByIdInAndNicknameContainingIgnoreCase(ids: Collection<Long>, nickname: String, pageable: Pageable): Page<PlayerEntity>

    fun findAllByIdInAndNationalityIgnoreCase(ids: Collection<Long>, nationality: String, pageable: Pageable): Page<PlayerEntity>

    fun findAllByIdInAndNicknameContainingIgnoreCaseAndNationalityIgnoreCase(ids: Collection<Long>, nickname: String, nationality: String, pageable: Pageable): Page<PlayerEntity>


}

