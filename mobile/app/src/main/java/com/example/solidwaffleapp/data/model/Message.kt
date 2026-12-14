package com.example.solidwaffleapp.data.model

import java.util.Date

data class Message(
    val id: String? = null,
    val sender: String,
    val receiver: String,
    val content: String,
    val projectId: String? = null,
    val createdAt: Date? = null
)
