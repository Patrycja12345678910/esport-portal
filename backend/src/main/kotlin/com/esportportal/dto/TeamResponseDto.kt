package com.esportportal.dto

data class TeamResponseDto(
    val id: Long,
    val name: String,
    val acronym: String?,
    val country: String?,
    val logoUrl: String?,
)
