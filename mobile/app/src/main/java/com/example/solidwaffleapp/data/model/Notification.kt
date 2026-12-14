package com.example.solidwaffleapp.data.model

import java.util.Date

data class Notification(
    val id: String? = null,
    val userId: String,
    val type: String,
    val message: String,
    val read: Boolean = false,
    val createdAt: Date? = null
)
