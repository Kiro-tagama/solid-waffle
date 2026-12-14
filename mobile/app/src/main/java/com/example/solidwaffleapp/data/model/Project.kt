package com.example.solidwaffleapp.data.model

import java.util.Date

data class Project(
    val id: String = "testId",
    val name: String,
    val description: String? = null,
    val ownerId: String = "",
    val tasks: List<Task> = emptyList(),
    val createdAt: Date? = null,
    val updatedAt: Date? = null,
    val owner: String = ownerId,
    val members: List<String> = emptyList()
)
