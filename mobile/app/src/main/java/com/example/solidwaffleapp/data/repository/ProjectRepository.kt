package com.example.solidwaffleapp.data.repository

import com.example.solidwaffleapp.data.api.ProjectApiService
import com.example.solidwaffleapp.data.api.TaskApiService
import com.example.solidwaffleapp.data.api.UserApiService
import com.example.solidwaffleapp.data.model.Project
import com.example.solidwaffleapp.data.model.Task
import com.example.solidwaffleapp.data.model.TaskStatus
import com.example.solidwaffleapp.data.model.Profile
import com.example.solidwaffleapp.data.store.UserSessionStore
import kotlinx.coroutines.flow.first

class ProjectRepository(
    private val projectApi: ProjectApiService,
    private val taskApi: TaskApiService,
    private val userApi: UserApiService,
    private val sessions: UserSessionStore
) {
    private suspend fun authorization(): String =
        "Bearer ${sessions.token() ?: error("Sessão não encontrada. Entre novamente.")}"

    suspend fun projects(): List<Project> = projectApi.getProjects(authorization())
    suspend fun project(id: String): Project = projectApi.getProject(authorization(), id)
    suspend fun tasks(projectId: String): List<Task> = taskApi.getTasks(authorization(), projectId)
    suspend fun users(): List<Profile> = userApi.getUsers(authorization()).users
    suspend fun currentUserId(): String? = sessions.profile.first()?.id
    suspend fun createProject(name: String, description: String): Project =
        projectApi.createProject(authorization(), Project(name = name, description = description))
    suspend fun updateProject(id: String, name: String, description: String): Project =
        projectApi.updateProject(authorization(), id, Project(name = name, description = description))
    suspend fun deleteProject(id: String) = projectApi.deleteProject(authorization(), id)
    suspend fun addMember(projectId: String, userId: String): Project =
        projectApi.addMember(authorization(), projectId, mapOf("userId" to userId))
    suspend fun removeMember(projectId: String, userId: String): Project =
        projectApi.removeMember(authorization(), projectId, mapOf("userId" to userId))
    suspend fun createTask(projectId: String, title: String, description: String): Task =
        taskApi.createTask(
            authorization(),
            Task(title = title, description = description, projectId = projectId, status = TaskStatus.TODO)
        )
}
