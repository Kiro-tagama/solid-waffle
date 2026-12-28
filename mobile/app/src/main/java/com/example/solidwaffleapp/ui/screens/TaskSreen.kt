package com.example.solidwaffleapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.solidwaffleapp.data.model.Project
import com.example.solidwaffleapp.data.model.Task
import com.example.solidwaffleapp.data.model.TaskStatus
import com.example.solidwaffleapp.ui.viewmodels.ProjectsUiState
import com.example.solidwaffleapp.ui.viewmodels.ProjectsViewModel
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonPrimitive

@Composable
fun TaskSreen(
    projectId: String,
    viewModel: ProjectsViewModel,
    navController: NavController,
    onOpenChat: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    var actionMenuExpanded by remember { mutableStateOf(false) }
    var showTaskDialog by remember { mutableStateOf(false) }
    var showMembersDialog by remember { mutableStateOf(false) }

    LaunchedEffect(projectId) { viewModel.loadProject(projectId) }
    LaunchedEffect(state.taskCreateComplete) {
        if (state.taskCreateComplete) {
            showTaskDialog = false
            viewModel.clearTaskCreateState()
        }
    }

    TaskScreenContent(
        state = state,
        selectedTab = selectedTab,
        actionMenuExpanded = actionMenuExpanded,
        onActionMenuExpandedChange = { actionMenuExpanded = it },
        onBack = { navController.popBackStack() },
        onOpenChat = onOpenChat,
        onCreateTask = { showTaskDialog = true },
        onManageMembers = {
            viewModel.loadAvailableUsers()
            showMembersDialog = true
        },
        onTabSelected = { selectedTab = it }
    )

    if (showTaskDialog) {
        TaskEditorDialog(
            saving = state.creatingTask,
            error = state.taskCreateError,
            onDismiss = {
                if (!state.creatingTask) {
                    showTaskDialog = false
                    viewModel.clearTaskCreateState()
                }
            },
            onCreate = { title, description -> viewModel.createTask(projectId, title, description) }
        )
    }

    if (showMembersDialog && state.selectedProject != null) {
        ProjectMembersDialog(
            state = state,
            onDismiss = {
                if (state.memberActionUserId == null) showMembersDialog = false
            },
            onAdd = { userId -> viewModel.changeProjectMember(projectId, userId, add = true) },
            onRemove = { userId -> viewModel.changeProjectMember(projectId, userId, add = false) }
        )
    }
}

@Composable
private fun TaskScreenContent(
    state: ProjectsUiState,
    selectedTab: Int,
    actionMenuExpanded: Boolean,
    onActionMenuExpandedChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onOpenChat: () -> Unit,
    onCreateTask: () -> Unit,
    onManageMembers: () -> Unit,
    onTabSelected: (Int) -> Unit
) {
    val tabs = listOf("A fazer", "Em progresso", "Concluídas")
    val status = listOf(TaskStatus.TODO, TaskStatus.IN_PROGRESS, TaskStatus.DONE)[selectedTab]
    val tasks = state.tasks.filter { it.status == status }
    val project = state.selectedProject
    val isOwner = project != null && state.currentUserId != null && project.ownerUserId == state.currentUserId

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize()) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Voltar")
                        }
                        Text(
                            project?.name ?: "Projeto",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(onClick = onOpenChat) { Text("Chat") }
                    }
                    project?.description?.takeIf { it.isNotBlank() }?.let {
                        Text(it, Modifier.padding(start = 44.dp), style = MaterialTheme.typography.bodyMedium)
                    }
                }
                TabRow(selectedTabIndex = selectedTab) {
                    tabs.forEachIndexed { index, title ->
                        Tab(selected = selectedTab == index, onClick = { onTabSelected(index) }, text = { Text(title) })
                    }
                }
                when {
                    state.loading -> Column(
                        Modifier.fillMaxWidth().padding(top = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) { CircularProgressIndicator() }
                    state.error != null -> Text(state.error, Modifier.padding(20.dp), color = MaterialTheme.colorScheme.error)
                    tasks.isEmpty() -> Text("Nenhuma tarefa nesta etapa.", Modifier.padding(20.dp), style = MaterialTheme.typography.bodyLarge)
                    else -> LazyColumn(
                        Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(tasks, key = { it.id ?: it.title }) { task -> TaskCard(task) }
                    }
                }
            }
            Box(Modifier.align(Alignment.BottomEnd).padding(16.dp)) {
                DropdownMenu(
                    expanded = actionMenuExpanded,
                    onDismissRequest = { onActionMenuExpandedChange(false) }
                ) {
                    DropdownMenuItem(
                        text = { Text("Adicionar tarefa") },
                        onClick = {
                            onActionMenuExpandedChange(false)
                            onCreateTask()
                        }
                    )
                    if (isOwner) {
                        DropdownMenuItem(
                            text = { Text("Gerenciar usuários") },
                            onClick = {
                                onActionMenuExpandedChange(false)
                                onManageMembers()
                            }
                        )
                    }
                }
                FloatingActionButton(onClick = { onActionMenuExpandedChange(true) }) {
                    Icon(Icons.Filled.Add, contentDescription = "Ações do projeto")
                }
            }
        }
    }
}

@Composable
private fun TaskCard(task: Task) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(task.title, style = MaterialTheme.typography.titleMedium)
            if (task.description.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(task.description, style = MaterialTheme.typography.bodyMedium)
            }
            task.dueDate?.let {
                Spacer(Modifier.height(8.dp))
                Text("Prazo: ${java.text.DateFormat.getDateInstance().format(it)}", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun TaskEditorDialog(
    saving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onCreate: (String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nova tarefa") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título") },
                    singleLine = true,
                    enabled = !saving
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descrição") },
                    minLines = 2,
                    maxLines = 4,
                    enabled = !saving
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            Button(onClick = { onCreate(title, description) }, enabled = !saving && title.isNotBlank()) {
                if (saving) CircularProgressIndicator() else Text("Criar")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !saving) { Text("Cancelar") } }
    )
}

@Composable
private fun ProjectMembersDialog(
    state: ProjectsUiState,
    onDismiss: () -> Unit,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit
) {
    val project = state.selectedProject ?: return
    val memberIds = project.members.mapNotNull { it.memberId() }.toSet()
    val ownerId = project.ownerUserId
    val busy = state.memberActionUserId != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Usuários do projeto") },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.membersError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                state.memberActionError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Text("Membros atuais", style = MaterialTheme.typography.titleSmall)
                if (memberIds.isEmpty()) Text("Nenhum membro encontrado.")
                memberIds.forEach { memberId ->
                    val profile = state.availableUsers.firstOrNull { it.id == memberId }
                    val memberName = project.members.firstOrNull { it.memberId() == memberId }?.memberName()
                        ?: profile?.name
                        ?: memberId
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(memberName, style = MaterialTheme.typography.bodyMedium)
                            if (memberId == ownerId) Text("Dono", style = MaterialTheme.typography.labelSmall)
                        }
                        if (memberId != ownerId) {
                            TextButton(onClick = { onRemove(memberId) }, enabled = !busy) {
                                if (state.memberActionUserId == memberId) CircularProgressIndicator()
                                else Text("Remover")
                            }
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text("Adicionar usuário", style = MaterialTheme.typography.titleSmall)
                when {
                    state.loadingUsers -> CircularProgressIndicator()
                    state.availableUsers.isEmpty() -> Text("Nenhum usuário disponível.")
                    state.availableUsers.none { it.id !in memberIds } -> Text("Todos os usuários já participam do projeto.")
                    else -> state.availableUsers.filter { it.id !in memberIds }.forEach { user ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(user.name, style = MaterialTheme.typography.bodyMedium)
                                Text(user.email, style = MaterialTheme.typography.labelSmall)
                            }
                            TextButton(onClick = { onAdd(user.id) }, enabled = !busy) {
                                if (state.memberActionUserId == user.id) CircularProgressIndicator()
                                else Text("Adicionar")
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text("Concluir") } }
    )
}

private fun JsonElement.memberId(): String? = when {
    isJsonPrimitive -> asString
    isJsonObject -> asJsonObject.get("_id")?.takeUnless { it.isJsonNull }?.asString
        ?: asJsonObject.get("id")?.takeUnless { it.isJsonNull }?.asString
    else -> null
}

private fun JsonElement.memberName(): String? = if (isJsonObject) {
    asJsonObject.get("name")?.takeUnless { it.isJsonNull }?.asString
} else null

@Preview(showBackground = true, name = "Tarefas do projeto")
@Composable
private fun TaskScreenPreview() {
    val owner = JsonObject().apply { addProperty("_id", "user-1"); addProperty("name", "Rodrigo") }
    MaterialTheme {
        TaskScreenContent(
            state = ProjectsUiState(
                currentUserId = "user-1",
                selectedProject = Project(
                    id = "1",
                    name = "Solid Waffle",
                    description = "Planejamento do aplicativo",
                    owner = owner,
                    members = listOf(JsonPrimitive("user-1"))
                ),
                tasks = listOf(
                    Task(id = "1", title = "Montar telas", description = "Criar os fluxos principais", projectId = "1", status = TaskStatus.TODO),
                    Task(id = "2", title = "Revisar navegação", description = "Validar as rotas do app", projectId = "1", status = TaskStatus.TODO)
                )
            ),
            selectedTab = 0,
            actionMenuExpanded = false,
            onActionMenuExpandedChange = {},
            onBack = {},
            onOpenChat = {},
            onCreateTask = {},
            onManageMembers = {},
            onTabSelected = {}
        )
    }
}
