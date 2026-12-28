package com.example.solidwaffleapp.data.model

import java.util.Date
import com.google.gson.annotations.SerializedName

enum class TaskStatus {
    @SerializedName("todo")
    TODO,
    @SerializedName("in-progress")
    IN_PROGRESS,
    @SerializedName("done")
    DONE
}

data class Task(
    @SerializedName(value = "_id", alternate = ["id"]) val id: String? = null,
    val title: String,
    val description: String = "",
    @SerializedName(value = "projectId", alternate = ["project"]) val projectId: String,
    val assignedTo: String? = null,
    val status: TaskStatus,
    val dueDate: Date? = null,
    val createdAt: Date? = null
)
