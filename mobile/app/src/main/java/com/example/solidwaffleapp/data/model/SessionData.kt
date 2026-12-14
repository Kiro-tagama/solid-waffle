package com.example.solidwaffleapp.data.model

data class SessionData(
    val userId: String,
    val token: String,
    val expiresAt: Long
)
