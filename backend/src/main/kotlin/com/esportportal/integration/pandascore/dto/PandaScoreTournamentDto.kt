package com.esportportal.integration.pandascore.dto

data class PandaScoreTournamentDto(
    val id: Long,
    val name: String?,
    val tier: String? = null
)