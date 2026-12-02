package com.esportportal.dto

data class PlayerResponseDto(
    val id: Long,
    val nickname: String,
    val firstName: String?,
    val lastName: String?,
    val nationality: String?,

)