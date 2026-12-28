package com.example.solidwaffleapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.solidwaffleapp.data.model.Project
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
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).clickable(onClick = onClick)) {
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
            Button(onClick = onConfirm, enabled = !deleting) {
                if (deleting) CircularProgressIndicator()
                else Text("Excluir")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !deleting) { Text("Cancelar") }
        }
    )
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
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome") },
                    singleLine = true,
                    enabled = !saving,
                    isError = name.isBlank()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descrição") },
                    enabled = !saving,
                    minLines = 2,
                    maxLines = 4
                )
                if (project != null) {
                    TextButton(onClick = onDelete, enabled = !saving) {
                        Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Text("Excluir projeto", color = MaterialTheme.colorScheme.error)
                    }
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(name, description) }, enabled = !saving && name.isNotBlank()) {
                if (saving) CircularProgressIndicator()
                else Text(if (project == null) "Criar" else "Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !saving) { Text("Cancelar") }
        }
    )
}

@Preview(showBackground = true, name = "Projetos")
@Composable
private fun HomeScreenPreview() {
    MaterialTheme {
        HomeScreenContent(
            state = ProjectsUiState(
                currentUserId = "user-1",
                projects = listOf(
                    Project(id = "1", name = "Solid Waffle", description = "App de gestão de projetos", owner = com.google.gson.JsonObject().apply { addProperty("_id", "user-1"); addProperty("name", "Rodrigo") }, members = listOf(JsonPrimitive("user-1"))),
                    Project(id = "2", name = "Site institucional", description = "Atualização do site", owner = com.google.gson.JsonObject().apply { addProperty("_id", "user-2"); addProperty("name", "Ana") })
                )
            ),
            menuExpanded = false,
            onMenuExpandedChange = {},
            onAddProject = {},
            onEditProject = {},
            onProjectClick = {}
        )
    }
}
