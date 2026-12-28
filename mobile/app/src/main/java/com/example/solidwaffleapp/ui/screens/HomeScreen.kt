package com.example.solidwaffleapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import com.example.solidwaffleapp.ui.components.WaffleCard
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.example.solidwaffleapp.ui.components.WaffleTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.solidwaffleapp.data.model.Project
import com.example.solidwaffleapp.data.model.Notification
import com.example.solidwaffleapp.ui.components.WaffleButton
import com.example.solidwaffleapp.ui.components.WaffleTextButton
import com.example.solidwaffleapp.ui.viewmodels.ProjectsUiState
import com.example.solidwaffleapp.ui.viewmodels.ProjectsViewModel
import com.google.gson.JsonPrimitive

@Composable
fun HomeScreen(navController: NavController, viewModel: ProjectsViewModel) {
    val state by viewModel.state.collectAsState()
    var menuExpanded by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var projectToEdit by remember { mutableStateOf<Project?>(null) }
    var projectToDelete by remember { mutableStateOf<Project?>(null) }
    var showNotifications by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.loadProjects() }
    LaunchedEffect(state.projectSaveComplete) {
        if (state.projectSaveComplete) {
            showCreateDialog = false
            projectToEdit = null
            viewModel.clearProjectSaveState()
        }
    }
    LaunchedEffect(state.projectDeleteComplete) {
        if (state.projectDeleteComplete) {
            projectToDelete = null
            viewModel.clearProjectDeleteState()
        }
    }

    HomeScreenContent(
        state = state,
        unreadCount = state.notifications.count { !it.read },
        onOpenNotifications = { showNotifications = true },
        menuExpanded = menuExpanded,
        onMenuExpandedChange = { menuExpanded = it },
        onAddProject = {
            viewModel.clearProjectSaveState()
            showCreateDialog = true
        },
        onEditProject = {
            viewModel.clearProjectSaveState()
            projectToEdit = it
        },
        onProjectClick = { navController.navigate("task/$it") }
    )

    if (showNotifications) {
        NotificationListDialog(
            state = state,
            onDismiss = { showNotifications = false },
            onMarkRead = { viewModel.markNotificationsRead() }
        )
    }

    if (showCreateDialog || projectToEdit != null) {
        val project = projectToEdit
        ProjectEditorDialog(
            project = project,
            saving = state.savingProject,
            error = state.projectSaveError,
            onDismiss = {
                if (!state.savingProject) {
                    showCreateDialog = false
                    projectToEdit = null
                    viewModel.clearProjectSaveState()
                }
            },
            onSave = { name, description -> viewModel.saveProject(project?.id, name, description) },
            onDelete = {
                project?.let {
                    projectToEdit = null
                    viewModel.clearProjectDeleteState()
                    projectToDelete = it
                }
            }
        )
    }

    projectToDelete?.let { project ->
        ProjectDeleteDialog(
            project = project,
            deleting = state.deletingProjectId == project.id,
            error = state.projectDeleteError,
            onDismiss = {
                if (state.deletingProjectId == null) {
                    projectToDelete = null
                    viewModel.clearProjectDeleteState()
                }
            },
            onConfirm = { viewModel.deleteProject(project.id) }
        )
    }
}

@Composable
private fun HomeScreenContent(
    state: ProjectsUiState,
    unreadCount: Int = 0,
    onOpenNotifications: () -> Unit = {},
    menuExpanded: Boolean,
    onMenuExpandedChange: (Boolean) -> Unit,
    onAddProject: () -> Unit,
    onEditProject: (Project) -> Unit,
    onProjectClick: (String) -> Unit
) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().padding(20.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Meus projetos",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Box {
                    IconButton(onClick = onOpenNotifications) {
                        Icon(Icons.Filled.Notifications, contentDescription = "Novidades")
                    }
                    if (unreadCount > 0) {
                        Surface(
                            modifier = Modifier.align(Alignment.TopEnd).padding(top = 2.dp, end = 2.dp),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.error
                        ) {
                            Text(
                                if (unreadCount > 9) "9+" else unreadCount.toString(),
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                color = MaterialTheme.colorScheme.onError,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
                Box {
                    IconButton(onClick = { onMenuExpandedChange(true) }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "Mais opções")
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { onMenuExpandedChange(false) }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Adicionar projeto") },
                            onClick = {
                                onMenuExpandedChange(false)
                                onAddProject()
                            }
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            when {
                state.loading && state.projects.isEmpty() -> Column(
                    Modifier.fillMaxWidth().padding(top = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) { CircularProgressIndicator() }
                state.error != null && state.projects.isEmpty() -> Text(state.error, color = MaterialTheme.colorScheme.error)
                state.projects.isEmpty() -> Text("Você ainda não participa de nenhum projeto.", style = MaterialTheme.typography.bodyLarge)
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.projects, key = { it.id }) { project ->
                        val isOwner = state.currentUserId != null && project.ownerUserId == state.currentUserId
                        ProjectCard(
                            project = project,
                            canEdit = isOwner,
                            onClick = { onProjectClick(project.id) },
                            onEdit = { onEditProject(project) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectCard(project: Project, canEdit: Boolean, onClick: () -> Unit, onEdit: () -> Unit) {
    WaffleCard(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(project.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                project.description?.takeIf { it.isNotBlank() }?.let {
                    Spacer(Modifier.height(5.dp))
                    Text(it, style = MaterialTheme.typography.bodyMedium)
                }
                project.ownerName?.takeIf { it.isNotBlank() }?.let {
                    Spacer(Modifier.height(8.dp))
                    Text("Responsável: $it", style = MaterialTheme.typography.labelMedium)
                }
                Text("${project.members.size} membros", style = MaterialTheme.typography.labelSmall)
            }
            if (canEdit) {
                Column {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Filled.Edit, contentDescription = "Editar ${project.name}")
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectDeleteDialog(
    project: Project,
    deleting: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Excluir projeto?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Deseja excluir o projeto ${project.name}?")
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            WaffleButton(onClick = onConfirm, enabled = !deleting) {
                if (deleting) CircularProgressIndicator()
                else Text("Excluir")
            }
        },
        dismissButton = {
            WaffleTextButton(onClick = onDismiss, enabled = !deleting) { Text("Cancelar") }
        }
    )
}

@Composable
private fun NotificationListDialog(
    state: ProjectsUiState,
    onDismiss: () -> Unit,
    onMarkRead: () -> Unit
) {
    val unread = state.notifications.any { !it.read }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Novidades") },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when {
                    state.notificationsLoading && state.notifications.isEmpty() -> CircularProgressIndicator()
                    state.notificationsError != null && state.notifications.isEmpty() ->
                        Text(state.notificationsError, color = MaterialTheme.colorScheme.error)
                    state.notifications.isEmpty() -> Text("Você está em dia. Nenhuma novidade por enquanto.")
                    else -> state.notifications.forEach { notification -> NotificationRow(notification) }
                }
            }
        },
        confirmButton = {
            if (unread) WaffleTextButton(onClick = { onMarkRead(); onDismiss() }) { Text("Marcar como lidas") }
        },
        dismissButton = { WaffleTextButton(onClick = onDismiss) { Text("Fechar") } }
    )
}

@Composable
private fun NotificationRow(notification: Notification) {
    WaffleCard(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(notification.message, style = MaterialTheme.typography.bodyMedium)
            Text(
                notification.createdAt?.let { java.text.DateFormat.getDateTimeInstance().format(it) } ?: notification.projectName,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ProjectEditorDialog(
    project: Project?,
    saving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
    onDelete: () -> Unit
) {
    var name by remember(project?.id) { mutableStateOf(project?.name.orEmpty()) }
    var description by remember(project?.id) { mutableStateOf(project?.description.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (project == null) "Adicionar projeto" else "Editar projeto") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                WaffleTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome") },
                    singleLine = true,
                    enabled = !saving,
                    isError = name.isBlank()
                )
                WaffleTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descrição") },
                    enabled = !saving,
                    minLines = 2,
                    maxLines = 4
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (project != null) {
                    WaffleTextButton(onClick = onDelete, enabled = !saving) {
                        Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Text("Excluir", color = MaterialTheme.colorScheme.error)
                    }
                }
                WaffleTextButton(onClick = onDismiss, enabled = !saving) { Text("Cancelar") }
                WaffleTextButton(
                    onClick = { onSave(name, description) },
                    enabled = !saving && name.isNotBlank()
                ) {
                    if (saving) CircularProgressIndicator(modifier = Modifier.size(18.dp))
                    else Text(if (project == null) "Criar" else "Salvar", color = MaterialTheme.colorScheme.primary)
                }
            }
        },
        dismissButton = {}
    )
}

@Preview(showBackground = true, name = "Projetos")
@Composable
private fun HomeScreenPreview() {
    MaterialTheme {
        HomeScreenContent(
            state = ProjectsUiState(
                currentUserId = "user-1",
                notifications = listOf(com.example.solidwaffleapp.data.model.Notification(
                    id = "n1", recipientId = "user-1", type = "project_added",
                    message = "Você foi incluído no projeto Solid Waffle", projectId = "1", projectName = "Solid Waffle"
                )),
                projects = listOf(
                    Project(id = "1", name = "Solid Waffle", description = "App de gestão de projetos", owner = com.google.gson.JsonObject().apply { addProperty("_id", "user-1"); addProperty("name", "Rodrigo") }, members = listOf(JsonPrimitive("user-1"))),
                    Project(id = "2", name = "Site institucional", description = "Atualização do site", owner = com.google.gson.JsonObject().apply { addProperty("_id", "user-2"); addProperty("name", "Ana") })
                )
            ),
            unreadCount = 1,
            menuExpanded = false,
            onMenuExpandedChange = {},
            onAddProject = {},
            onEditProject = {},
            onProjectClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Home vazia")
@Composable
private fun HomeEmptyPreview() {
    MaterialTheme {
        HomeScreenContent(
            state = ProjectsUiState(), menuExpanded = false,
            onMenuExpandedChange = {}, onAddProject = {}, onEditProject = {}, onProjectClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Menu da Home aberto")
@Composable
private fun HomeMenuPreview() {
    MaterialTheme {
        HomeScreenContent(
            state = ProjectsUiState(), menuExpanded = true,
            onMenuExpandedChange = {}, onAddProject = {}, onEditProject = {}, onProjectClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Home carregando")
@Composable
private fun HomeLoadingPreview() {
    MaterialTheme {
        HomeScreenContent(
            state = ProjectsUiState(loading = true), menuExpanded = false,
            onMenuExpandedChange = {}, onAddProject = {}, onEditProject = {}, onProjectClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Home com erro")
@Composable
private fun HomeErrorPreview() {
    MaterialTheme {
        HomeScreenContent(
            state = ProjectsUiState(error = "Não foi possível carregar os projetos."), menuExpanded = false,
            onMenuExpandedChange = {}, onAddProject = {}, onEditProject = {}, onProjectClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Card de projeto")
@Composable
private fun ProjectCardPreview() {
    MaterialTheme {
        ProjectCard(
            project = Project(id = "1", name = "Solid Waffle", description = "Planejamento do aplicativo", members = listOf(JsonPrimitive("u1"))),
            canEdit = true, onClick = {}, onEdit = {}
        )
    }
}

@Preview(showBackground = true, name = "Adicionar projeto")
@Composable
private fun CreateProjectDialogPreview() {
    MaterialTheme {
        ProjectEditorDialog(project = null, saving = false, error = null, onDismiss = {}, onSave = { _, _ -> }, onDelete = {})
    }
}

@Preview(showBackground = true, name = "Editar projeto")
@Composable
private fun EditProjectDialogPreview() {
    MaterialTheme {
        ProjectEditorDialog(
            project = Project(id = "1", name = "Solid Waffle", description = "Planejamento do aplicativo"),
            saving = false, error = null, onDismiss = {}, onSave = { _, _ -> }, onDelete = {}
        )
    }
}

@Preview(showBackground = true, name = "Confirmar exclusão")
@Composable
private fun DeleteProjectDialogPreview() {
    MaterialTheme {
        ProjectDeleteDialog(
            project = Project(id = "1", name = "Solid Waffle"), deleting = false,
            error = null, onDismiss = {}, onConfirm = {}
        )
    }
}

@Preview(showBackground = true, name = "Novidades")
@Composable
private fun NotificationDialogPreview() {
    MaterialTheme {
        NotificationListDialog(
            state = ProjectsUiState(
                notifications = listOf(
                    Notification(
                        id = "n1", recipientId = "user-1", type = "project_added",
                        message = "Você foi incluído no projeto Solid Waffle", projectId = "1", projectName = "Solid Waffle"
                    ),
                    Notification(
                        id = "n2", recipientId = "user-1", type = "chat_message",
                        message = "Nova mensagem de Ana em Solid Waffle", projectId = "1", projectName = "Solid Waffle", read = true
                    )
                )
            ), onDismiss = {}, onMarkRead = {}
        )
    }
}
