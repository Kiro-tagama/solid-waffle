package com.example.solidwaffleapp.data.repository

import com.example.solidwaffleapp.data.api.ProjectApiService
import com.example.solidwaffleapp.data.api.NotificationApiService
import com.example.solidwaffleapp.data.api.TaskApiService
import com.example.solidwaffleapp.data.api.UserApiService
import com.example.solidwaffleapp.data.model.Project
import com.example.solidwaffleapp.data.model.Notification
import com.example.solidwaffleapp.data.model.Task
import com.example.solidwaffleapp.data.model.TaskStatus
import com.example.solidwaffleapp.data.model.Profile
import com.example.solidwaffleapp.data.store.UserSessionStore
import kotlinx.coroutines.flow.first

class ProjectRepository(
    private val projectApi: ProjectApiService,
    private val taskApi: TaskApiService,
    private val userApi: UserApiService,
    private val notificationApi: NotificationApiService,
    private val sessions: UserSessionStore
) {
    private suspend fun authorization(): String =
        "Bearer ${sessions.token() ?: error("Sessão não encontrada. Entre novamente.")}"

    suspend fun projects(): List<Project> = projectApi.getProjects(authorization())
    suspend fun project(id: String): Project = projectApi.getProject(authorization(), id)
    suspend fun tasks(projectId: String): List<Task> = taskApi.getTasks(authorization(), projectId)
    suspend fun users(): List<Profile> = userApi.getUsers(authorization()).users
    suspend fun notifications(): List<Notification> = notificationApi.getNotifications(authorization())
    suspend fun markNotificationsRead() = notificationApi.markAllRead(authorization())
    suspend fun currentUserId(): String? = sessions.profile.first()?.id
    suspend fun createProject(name: String, description: String): Project =
        projectApi.createProject(authorization(), Project(name = name, description = description))
    suspend fun updateProject(id: String, name: String, description: String): Project =
        projectApi.updateProject(authorization(), id, Project(name = name, description = description))
    suspend fun deleteProject(id: String) {
        val response = projectApi.deleteProject(authorization(), id)
        if (!response.isSuccessful && response.code() != 404) {
            throw retrofit2.HttpException(response)
        }
    }
    suspend fun addMember(projectId: String, userId: String): Project =
        projectApi.addMember(authorization(), projectId, mapOf("userId" to userId))
    suspend fun removeMember(projectId: String, userId: String): Project =
        projectApi.removeMember(authorization(), projectId, mapOf("userId" to userId))
    suspend fun createTask(projectId: String, title: String, description: String): Task =
        taskApi.createTask(
            authorization(),
            Task(title = title, description = description, projectId = projectId, status = TaskStatus.TODO)
        )
    suspend fun updateTask(task: Task): Task = taskApi.updateTask(authorization(), requireNotNull(task.id), task)
    suspend fun updateTaskStatus(taskId: String, status: TaskStatus): Task =
        taskApi.updateTaskStatus(authorization(), taskId, mapOf("status" to status.apiValue))

    private val TaskStatus.apiValue: String
        get() = when (this) {
            TaskStatus.TODO -> "todo"
            TaskStatus.IN_PROGRESS -> "in-progress"
            TaskStatus.DONE -> "done"
        }
}
