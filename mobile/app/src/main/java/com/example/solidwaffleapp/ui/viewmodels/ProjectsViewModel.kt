package com.example.solidwaffleapp.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.solidwaffleapp.data.model.Project
import com.example.solidwaffleapp.data.model.Profile
import com.example.solidwaffleapp.data.model.Notification
import com.example.solidwaffleapp.data.model.Task
import com.example.solidwaffleapp.data.repository.ProjectRepository
import com.example.solidwaffleapp.data.trace.AppTrace
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProjectsUiState(
    val projects: List<Project> = emptyList(),
    val selectedProject: Project? = null,
    val tasks: List<Task> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val currentUserId: String? = null,
    val savingProject: Boolean = false,
    val projectSaveError: String? = null,
    val projectSaveComplete: Boolean = false,
    val deletingProjectId: String? = null,
    val projectDeleteError: String? = null,
    val projectDeleteComplete: Boolean = false,
    val availableUsers: List<Profile> = emptyList(),
    val loadingUsers: Boolean = false,
    val membersError: String? = null,
    val memberActionUserId: String? = null,
    val memberActionError: String? = null,
    val creatingTask: Boolean = false,
    val taskCreateError: String? = null,
    val taskCreateComplete: Boolean = false,
    val updatingTaskId: String? = null,
    val taskUpdateError: String? = null,
    val taskUpdateComplete: Boolean = false,
    val notifications: List<Notification> = emptyList(),
    val notificationsLoading: Boolean = false,
    val notificationsError: String? = null
)

class ProjectsViewModel(private val repository: ProjectRepository) : ViewModel() {
    private val _state = MutableStateFlow(ProjectsUiState())
    val state = _state.asStateFlow()

    fun loadProjects() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            runCatching { repository.projects() to repository.currentUserId() }
                .onSuccess { (projects, userId) -> _state.value = _state.value.copy(projects = projects, currentUserId = userId, loading = false) }
                .onFailure { _state.value = _state.value.copy(loading = false, error = it.message ?: "Não foi possível carregar os projetos.") }
        }
    }

    fun loadProject(id: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            runCatching { Triple(repository.project(id), repository.tasks(id), repository.currentUserId()) }
                .onSuccess { (project, tasks, userId) ->
                    _state.value = _state.value.copy(
                        selectedProject = project,
                        tasks = tasks,
                        currentUserId = userId ?: _state.value.currentUserId,
                        loading = false
                    )
                }
                .onFailure { _state.value = _state.value.copy(loading = false, error = it.message ?: "Não foi possível carregar as tarefas.") }
        }
    }

    fun saveProject(id: String?, name: String, description: String) {
        if (name.isBlank()) {
            _state.value = _state.value.copy(projectSaveError = "Informe o nome do projeto.")
            return
        }
        viewModelScope.launch {
            AppTrace.event("project", if (id == null) "create started" else "update started")
            _state.value = _state.value.copy(savingProject = true, projectSaveError = null, projectSaveComplete = false)
            runCatching {
                if (id == null) repository.createProject(name.trim(), description.trim())
                else repository.updateProject(id, name.trim(), description.trim())
            }.onSuccess { savedProject ->
                AppTrace.event("project", if (id == null) "create succeeded" else "update succeeded")
                _state.value = _state.value.copy(
                    selectedProject = if (id == null) _state.value.selectedProject else savedProject,
                    savingProject = false,
                    projectSaveComplete = true
                )
                loadProjects()
            }.onFailure {
                AppTrace.event("project", "save failed type=${it.javaClass.simpleName}")
                _state.value = _state.value.copy(
                    savingProject = false,
                    projectSaveError = it.message ?: "Não foi possível salvar o projeto."
                )
            }
        }
    }

    fun clearProjectSaveState() {
        _state.value = _state.value.copy(projectSaveError = null, projectSaveComplete = false)
    }

    fun deleteProject(id: String) {
        viewModelScope.launch {
            AppTrace.event("project", "delete started")
            _state.value = _state.value.copy(
                deletingProjectId = id,
                projectDeleteError = null,
                projectDeleteComplete = false
            )
            runCatching { repository.deleteProject(id) }
                .onSuccess {
                    AppTrace.event("project", "delete succeeded")
                    _state.value = _state.value.copy(
                        projects = _state.value.projects.filterNot { it.id == id },
                        deletingProjectId = null,
                        projectDeleteComplete = true,
                        projectDeleteError = null
                    )
                }
                .onFailure {
                    AppTrace.event("project", "delete failed type=${it.javaClass.simpleName}")
                    _state.value = _state.value.copy(
                        deletingProjectId = null,
                        projectDeleteError = it.message ?: "Não foi possível excluir o projeto."
                    )
                }
        }
    }

    fun clearProjectDeleteState() {
        _state.value = _state.value.copy(projectDeleteError = null, projectDeleteComplete = false)
    }

    fun loadAvailableUsers() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loadingUsers = true, membersError = null)
            runCatching { repository.users() }
                .onSuccess { _state.value = _state.value.copy(availableUsers = it, loadingUsers = false) }
                .onFailure {
                    _state.value = _state.value.copy(
                        loadingUsers = false,
                        membersError = it.message ?: "Não foi possível carregar os usuários."
                    )
                }
        }
    }

    fun changeProjectMember(projectId: String, userId: String, add: Boolean) {
        viewModelScope.launch {
            _state.value = _state.value.copy(memberActionUserId = userId, memberActionError = null)
            runCatching {
                if (add) repository.addMember(projectId, userId)
                else repository.removeMember(projectId, userId)
            }.onSuccess {
                _state.value = _state.value.copy(memberActionUserId = null)
                loadProject(projectId)
            }.onFailure {
                _state.value = _state.value.copy(
                    memberActionUserId = null,
                    memberActionError = it.message ?: "Não foi possível atualizar os membros."
                )
            }
        }
    }

    fun createTask(projectId: String, title: String, description: String) {
        if (title.isBlank()) {
            _state.value = _state.value.copy(taskCreateError = "Informe o título da tarefa.")
            return
        }
        viewModelScope.launch {
            AppTrace.event("task", "create started")
            _state.value = _state.value.copy(creatingTask = true, taskCreateError = null, taskCreateComplete = false)
            runCatching { repository.createTask(projectId, title.trim(), description.trim()) }
                .onSuccess {
                    AppTrace.event("task", "create succeeded")
                    _state.value = _state.value.copy(creatingTask = false, taskCreateComplete = true)
                    loadProject(projectId)
                }
                .onFailure {
                    AppTrace.event("task", "create failed type=${it.javaClass.simpleName}")
                    _state.value = _state.value.copy(
                        creatingTask = false,
                        taskCreateError = it.message ?: "Não foi possível criar a tarefa."
                    )
                }
        }
    }

    fun clearTaskCreateState() {
        _state.value = _state.value.copy(taskCreateError = null, taskCreateComplete = false)
    }

    fun updateTask(task: Task, title: String, description: String) {
        val id = task.id ?: return
        if (title.isBlank()) {
            _state.value = _state.value.copy(taskUpdateError = "Informe o título da tarefa.")
            return
        }
        viewModelScope.launch {
            AppTrace.event("task", "update started")
            _state.value = _state.value.copy(updatingTaskId = id, taskUpdateError = null, taskUpdateComplete = false)
            runCatching { repository.updateTask(task.copy(title = title.trim(), description = description.trim())) }
                .onSuccess { updated ->
                    AppTrace.event("task", "update succeeded")
                    _state.value = _state.value.copy(
                        tasks = _state.value.tasks.map { if (it.id == id) updated else it },
                        updatingTaskId = null,
                        taskUpdateComplete = true,
                        taskUpdateError = null
                    )
                }
                .onFailure {
                    AppTrace.event("task", "update failed type=${it.javaClass.simpleName}")
                    _state.value = _state.value.copy(
                        updatingTaskId = null,
                        taskUpdateError = it.message ?: "Não foi possível atualizar a tarefa."
                    )
                }
        }
    }

    fun updateTaskStatus(task: Task, status: com.example.solidwaffleapp.data.model.TaskStatus) {
        val id = task.id ?: return
        viewModelScope.launch {
            AppTrace.event("task", "status update started")
            _state.value = _state.value.copy(updatingTaskId = id, taskUpdateError = null)
            runCatching { repository.updateTaskStatus(id, status) }
                .onSuccess { updated ->
                    AppTrace.event("task", "status update succeeded")
                    _state.value = _state.value.copy(
                        tasks = _state.value.tasks.map { if (it.id == id) updated else it },
                        updatingTaskId = null,
                        taskUpdateError = null
                    )
                }
                .onFailure {
                    AppTrace.event("task", "status update failed type=${it.javaClass.simpleName}")
                    _state.value = _state.value.copy(
                        updatingTaskId = null,
                        taskUpdateError = it.message ?: "Não foi possível alterar o status."
                    )
                }
        }
    }

    fun clearTaskUpdateState() {
        _state.value = _state.value.copy(taskUpdateError = null, taskUpdateComplete = false)
    }

    fun loadNotifications() {
        if (_state.value.notificationsLoading) return
        viewModelScope.launch {
            _state.value = _state.value.copy(notificationsLoading = true, notificationsError = null)
            runCatching { repository.notifications() }
                .onSuccess { notifications ->
                    _state.value = _state.value.copy(notifications = notifications, notificationsLoading = false)
                }
                .onFailure {
                    _state.value = _state.value.copy(
                        notificationsLoading = false,
                        notificationsError = it.message ?: "Não foi possível carregar as novidades."
                    )
                }
        }
    }

    fun markNotificationsRead() {
        viewModelScope.launch {
            runCatching { repository.markNotificationsRead() }
                .onSuccess {
                    _state.value = _state.value.copy(notifications = _state.value.notifications.map { it.copy(read = true) })
                }
                .onFailure {
                    _state.value = _state.value.copy(
                        notificationsError = it.message ?: "Não foi possível marcar as novidades como lidas."
                    )
                }
        }
    }

    class Factory(private val repository: ProjectRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(ProjectsViewModel::class.java))
            return ProjectsViewModel(repository) as T
        }
    }
}
