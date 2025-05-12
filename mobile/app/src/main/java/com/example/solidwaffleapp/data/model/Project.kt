package com.example.solidwaffleapp.data.model

data class Project(
    val id: String,
    val name: String,
    val description: String,
    val ownerId: String,
    val tasks: List<Task>,
    val createdAt: String,
    val updatedAt: String
)

data class Task(
    val id: String,
    val title: String,
    val description: String,
    val status: String,
    val assignedTo: String?,
    val createdAt: String,
    val updatedAt: String
) 