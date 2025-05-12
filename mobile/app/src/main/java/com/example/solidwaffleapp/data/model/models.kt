package com.example.solidwaffleapp.data.model

import java.util.Date

data class User(
    val id: String? = null,
    val name: String,
    val email: String,
    val password: String,
    val provider: String = "local", // "local", "google", "github"
    val providerId: String? = null,
    // val role: String = "user", // "user" or "admin"
    val createdAt: Date? = null
)

data class SessionData(
    val userId: String,
    val token: String,
    val expiresAt: Long
)

data class Project(
    val id: String = "testId",
    val name: String,
    val description: String? = null,
    val owner: String, // User ID
    val members: List<String> = emptyList(), // List of User IDs
    val createdAt: Date? = null
)

enum class TaskStatus {
    TODO,
    IN_PROGRESS,
    DONE
}

data class Task(
    val id: String? = null,
    val title: String,
    val description: String = "",
    val projectId: String, // Project ID
    val assignedTo: String? = null, // User ID
    val status: TaskStatus, // "todo", "in-progress", "done"
    val dueDate: Date? = null,
    val createdAt: Date? = null
)

data class Message(
    val id: String? = null,
    val sender: String, // User ID
    val receiver: String, // User ID
    val content: String,
    val projectId: String? = null, // Project ID (optional)
    val createdAt: Date? = null
)

data class Notification(
    val id: String? = null,
    val userId: String, // User ID
    val type: String, // "task_assigned", "project_invite", "message_received"
    val message: String,
    val read: Boolean = false,
    val createdAt: Date? = null
)
