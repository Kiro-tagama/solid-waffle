package com.example.solidwaffleapp.data.model

import java.util.Date

enum class TaskStatus {
    TODO,
    IN_PROGRESS,
    DONE
}

data class Task(
    val id: String? = null,
    val title: String,
    val description: String = "",
    val projectId: String,
    val assignedTo: String? = null,
    val status: TaskStatus,
    val dueDate: Date? = null,
    val createdAt: Date? = null
)
