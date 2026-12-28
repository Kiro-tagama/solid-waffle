package com.example.solidwaffleapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import com.example.solidwaffleapp.ui.components.WaffleCard
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.example.solidwaffleapp.ui.components.WaffleTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import androidx.navigation.NavController
import com.example.solidwaffleapp.data.model.Project
import com.example.solidwaffleapp.data.model.Task
import com.example.solidwaffleapp.data.model.TaskStatus
import com.example.solidwaffleapp.ui.components.WaffleButton
import com.example.solidwaffleapp.ui.components.WaffleOutlinedButton
import com.example.solidwaffleapp.ui.components.WaffleTextButton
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
    var selectedTaskId by remember { mutableStateOf<String?>(null) }
    var showEditTaskDialog by remember { mutableStateOf(false) }
    var showProjectDetails by remember { mutableStateOf(false) }
    var showProjectEditor by remember { mutableStateOf(false) }

    LaunchedEffect(projectId) { viewModel.loadProject(projectId) }
    LaunchedEffect(state.taskCreateComplete) {
        if (state.taskCreateComplete) {
            showTaskDialog = false
            viewModel.clearTaskCreateState()
        }
    }
    LaunchedEffect(state.taskUpdateComplete) {
        if (state.taskUpdateComplete) {
            showEditTaskDialog = false
            viewModel.clearTaskUpdateState()
        }
    }
    LaunchedEffect(state.projectSaveComplete) {
        if (state.projectSaveComplete) {
            showProjectEditor = false
            showProjectDetails = false
            viewModel.clearProjectSaveState()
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
        onTaskClick = { selectedTaskId = it.id },
        onTaskStatusChange = { task, status -> viewModel.updateTaskStatus(task, status) },
        onViewProjectDetails = { showProjectDetails = true },
        onTabSelected = { selectedTab = it }
    )

    if (showTaskDialog) {
        TaskEditorDialog(
            task = null,
            saving = state.creatingTask,
            error = state.taskCreateError,
            onDismiss = {
                if (!state.creatingTask) {
                    showTaskDialog = false
                    viewModel.clearTaskCreateState()
                }
            },
            onSave = { title, description -> viewModel.createTask(projectId, title, description) }
        )
    }

    val selectedTask = state.tasks.firstOrNull { it.id == selectedTaskId }
    selectedTask?.let { task ->
        if (showEditTaskDialog) {
            TaskEditorDialog(
                task = task,
                saving = state.updatingTaskId == task.id,
                error = state.taskUpdateError,
                onDismiss = {
                    if (state.updatingTaskId == null) {
                        showEditTaskDialog = false
                        viewModel.clearTaskUpdateState()
                    }
                },
                onSave = { title, description -> viewModel.updateTask(task, title, description) }
            )
        } else {
            TaskDetailDialog(
                task = task,
                updating = state.updatingTaskId == task.id,
                error = state.taskUpdateError,
                onDismiss = { selectedTaskId = null; viewModel.clearTaskUpdateState() },
                onEdit = { viewModel.clearTaskUpdateState(); showEditTaskDialog = true },
                onStatusChange = { viewModel.updateTaskStatus(task, it) }
            )
        }
    }

    state.selectedProject?.let { project ->
        if (showProjectEditor) {
            ProjectEditDialog(
                project = project,
                saving = state.savingProject,
                error = state.projectSaveError,
                onDismiss = {
                    if (!state.savingProject) {
                        showProjectEditor = false
                        viewModel.clearProjectSaveState()
                    }
                },
                onSave = { name, description -> viewModel.saveProject(project.id, name, description) }
            )
        } else if (showProjectDetails) {
            ProjectDescriptionDialog(
                project = project,
                canEdit = state.currentUserId != null && project.ownerUserId == state.currentUserId,
                onDismiss = { showProjectDetails = false },
                onEdit = {
                    showProjectDetails = false
                    viewModel.clearProjectSaveState()
                    showProjectEditor = true
                }
            )
        }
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
    onTaskClick: (Task) -> Unit,
    onTaskStatusChange: (Task, TaskStatus) -> Unit,
    onViewProjectDetails: () -> Unit,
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
                        WaffleOutlinedButton(onClick = onOpenChat) { Text("Chat") }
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
                if (!state.loading && state.error == null) TaskCountsSummary(state.tasks)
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
                        items(tasks, key = { it.id ?: it.title }) { task ->
                            TaskCard(
                                task = task,
                                onClick = { onTaskClick(task) },
                                onStatusChange = { onTaskStatusChange(task, it) }
                            )
                        }
                    }
                }
            }
            Box(Modifier.align(Alignment.BottomEnd).padding(16.dp)) {
                DropdownMenu(
                    expanded = actionMenuExpanded,
                    onDismissRequest = { onActionMenuExpandedChange(false) }
                ) {
                    DropdownMenuItem(
                        text = { Text("Descrição do projeto") },
                        leadingIcon = { Icon(Icons.Filled.Info, contentDescription = null) },
                        onClick = {
                            onActionMenuExpandedChange(false)
                            onViewProjectDetails()
                        }
                    )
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
private fun TaskCard(task: Task, onClick: () -> Unit, onStatusChange: (TaskStatus) -> Unit) {
    var dragDistance by remember(task.id, task.status) { mutableStateOf(0f) }
    val swipeDirection = when {
        dragDistance > 8f -> 1
        dragDistance < -8f -> -1
        else -> 0
    }
    val targetStatus = when (swipeDirection) {
        1 -> nextTaskStatus(task.status, forward = true)
        -1 -> nextTaskStatus(task.status, forward = false)
        else -> null
    }
    Box(Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium)) {
        if (swipeDirection != 0) {
            Box(
                Modifier
                    .matchParentSize()
                    .background(if (swipeDirection > 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.tertiaryContainer)
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    targetStatus?.label ?: "Limite do fluxo",
                    modifier = Modifier.align(if (swipeDirection > 0) Alignment.CenterStart else Alignment.CenterEnd),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
        WaffleCard(
            Modifier
                .fillMaxWidth()
                .offset { IntOffset(dragDistance.roundToInt(), 0) }
                .pointerInput(task.id, task.status) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, amount ->
                            dragDistance = (dragDistance + amount).coerceIn(-140f, 140f)
                            change.consume()
                        },
                        onDragEnd = {
                            val nextStatus = if (dragDistance > 80f) nextTaskStatus(task.status, true)
                            else if (dragDistance < -80f) nextTaskStatus(task.status, false)
                            else null
                            dragDistance = 0f
                            nextStatus?.let(onStatusChange)
                        },
                        onDragCancel = { dragDistance = 0f }
                    )
                }
                .clickable(onClick = onClick)
        ) {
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
}

private fun nextTaskStatus(status: TaskStatus, forward: Boolean): TaskStatus? = when {
    forward && status == TaskStatus.TODO -> TaskStatus.IN_PROGRESS
    forward && status == TaskStatus.IN_PROGRESS -> TaskStatus.DONE
    !forward && status == TaskStatus.DONE -> TaskStatus.IN_PROGRESS
    !forward && status == TaskStatus.IN_PROGRESS -> TaskStatus.TODO
    else -> null
}

@Composable
private fun TaskEditorDialog(
    task: Task?,
    saving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var title by remember(task?.id) { mutableStateOf(task?.title.orEmpty()) }
    var description by remember(task?.id) { mutableStateOf(task?.description.orEmpty()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (task == null) "Nova tarefa" else "Editar tarefa") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                WaffleTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título") },
                    singleLine = true,
                    enabled = !saving
                )
                WaffleTextField(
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
            WaffleButton(onClick = { onSave(title, description) }, enabled = !saving && title.isNotBlank()) {
                if (saving) CircularProgressIndicator() else Text(if (task == null) "Criar" else "Salvar")
            }
        },
        dismissButton = { WaffleTextButton(onClick = onDismiss, enabled = !saving) { Text("Cancelar") } }
    )
}

@Composable
private fun TaskDetailDialog(
    task: Task,
    updating: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onStatusChange: (TaskStatus) -> Unit
) {
    var statusMenuExpanded by remember(task.id) { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(task.title) },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Descrição", style = MaterialTheme.typography.titleSmall)
                Text(task.description.ifBlank { "Esta tarefa não tem descrição." }, style = MaterialTheme.typography.bodyLarge)
                Text("Status", style = MaterialTheme.typography.titleSmall)
                Box {
                    WaffleOutlinedButton(onClick = { statusMenuExpanded = true }, enabled = !updating) {
                        Text(task.status.label)
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = "Alterar status")
                    }
                    DropdownMenu(expanded = statusMenuExpanded, onDismissRequest = { statusMenuExpanded = false }) {
                        TaskStatus.values().forEach { status ->
                            DropdownMenuItem(
                                text = { Text(status.label) },
                                onClick = {
                                    statusMenuExpanded = false
                                    if (status != task.status) onStatusChange(status)
                                }
                            )
                        }
                    }
                }
                if (updating) CircularProgressIndicator()
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = { WaffleTextButton(onClick = onEdit, enabled = !updating) { Text("Editar") } },
        dismissButton = { WaffleTextButton(onClick = onDismiss, enabled = !updating) { Text("Fechar") } }
    )
}

private val TaskStatus.label: String
    get() = when (this) {
        TaskStatus.TODO -> "A fazer"
        TaskStatus.IN_PROGRESS -> "Em progresso"
        TaskStatus.DONE -> "Concluída"
    }

@Composable
private fun TaskCountsSummary(tasks: List<Task>) {
    WaffleCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("${tasks.size} tarefas no total", style = MaterialTheme.typography.titleSmall)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(TaskStatus.TODO, TaskStatus.IN_PROGRESS, TaskStatus.DONE).forEach { status ->
                    val count = tasks.count { it.status == status }
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(count.toString(), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Text(status.label, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectDescriptionDialog(
    project: Project,
    canEdit: Boolean,
    onDismiss: () -> Unit,
    onEdit: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(project.name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Descrição", style = MaterialTheme.typography.titleSmall)
                Text(project.description?.takeIf { it.isNotBlank() } ?: "Este projeto não tem descrição.")
            }
        },
        confirmButton = { if (canEdit) WaffleTextButton(onClick = onEdit) { Text("Editar projeto") } },
        dismissButton = { WaffleTextButton(onClick = onDismiss) { Text("Fechar") } }
    )
}

@Composable
private fun ProjectEditDialog(
    project: Project,
    saving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by remember(project.id) { mutableStateOf(project.name) }
    var description by remember(project.id) { mutableStateOf(project.description.orEmpty()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar projeto") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                WaffleTextField(value = name, onValueChange = { name = it }, label = { Text("Nome") }, enabled = !saving, singleLine = true)
                WaffleTextField(value = description, onValueChange = { description = it }, label = { Text("Descrição") }, enabled = !saving, minLines = 3, maxLines = 6)
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            WaffleButton(onClick = { onSave(name, description) }, enabled = !saving && name.isNotBlank()) {
                if (saving) CircularProgressIndicator() else Text("Salvar")
            }
        },
        dismissButton = { WaffleTextButton(onClick = onDismiss, enabled = !saving) { Text("Cancelar") } }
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
                            WaffleTextButton(onClick = { onRemove(memberId) }, enabled = !busy) {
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
                            WaffleTextButton(onClick = { onAdd(user.id) }, enabled = !busy) {
                                if (state.memberActionUserId == user.id) CircularProgressIndicator()
                                else Text("Adicionar")
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { WaffleTextButton(onClick = onDismiss, enabled = !busy) { Text("Concluir") } }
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
            onTaskClick = {},
            onTaskStatusChange = { _, _ -> },
            onViewProjectDetails = {},
            onTabSelected = {}
        )
    }
}

@Preview(showBackground = true, name = "Menu de ações do projeto")
@Composable
private fun ProjectActionsPreview() {
    val owner = JsonObject().apply { addProperty("_id", "user-1"); addProperty("name", "Rodrigo") }
    MaterialTheme {
        TaskScreenContent(
            state = ProjectsUiState(currentUserId = "user-1", selectedProject = Project(id = "1", name = "Solid Waffle", owner = owner)),
            selectedTab = 0, actionMenuExpanded = true, onActionMenuExpandedChange = {}, onBack = {},
            onOpenChat = {}, onCreateTask = {}, onManageMembers = {}, onTaskClick = {},
            onTaskStatusChange = { _, _ -> }, onViewProjectDetails = {}, onTabSelected = {}
        )
    }
}

@Preview(showBackground = true, name = "Descrição do projeto")
@Composable
private fun ProjectDescriptionPreview() {
    MaterialTheme {
        ProjectDescriptionDialog(
            project = Project(id = "1", name = "Solid Waffle", description = "Aplicativo de gestão de projetos e tarefas."),
            canEdit = false, onDismiss = {}, onEdit = {}
        )
    }
}

@Preview(showBackground = true, name = "Editar projeto")
@Composable
private fun ProjectEditPreview() {
    MaterialTheme {
        ProjectEditDialog(
            project = Project(id = "1", name = "Solid Waffle", description = "Aplicativo de gestão de projetos."),
            saving = false, error = null, onDismiss = {}, onSave = { _, _ -> }
        )
    }
}

@Preview(showBackground = true, name = "Card de tarefa")
@Composable
private fun TaskCardPreview() {
    MaterialTheme {
        TaskCard(
            Task(id = "1", title = "Revisar navegação", description = "Validar as rotas do app", projectId = "1", status = TaskStatus.TODO),
            onClick = {}, onStatusChange = {}
        )
    }
}

@Preview(showBackground = true, name = "Contagem de tarefas")
@Composable
private fun TaskCountsSummaryPreview() {
    MaterialTheme {
        TaskCountsSummary(
            listOf(
                Task(id = "1", title = "Tarefa 1", projectId = "p", status = TaskStatus.TODO),
                Task(id = "2", title = "Tarefa 2", projectId = "p", status = TaskStatus.IN_PROGRESS),
                Task(id = "3", title = "Tarefa 3", projectId = "p", status = TaskStatus.DONE)
            )
        )
    }
}

@Preview(showBackground = true, name = "Criar tarefa")
@Composable
private fun TaskEditorDialogPreview() {
    MaterialTheme { TaskEditorDialog(task = null, saving = false, error = null, onDismiss = {}, onSave = { _, _ -> }) }
}

@Preview(showBackground = true, name = "Detalhes da tarefa")
@Composable
private fun TaskDetailDialogPreview() {
    MaterialTheme {
        TaskDetailDialog(
            task = Task(
                id = "1", title = "Revisar navegação",
                description = "Validar todas as rotas do aplicativo, conferir os estados de retorno e ajustar os destinos que ainda estiverem incorretos.",
                projectId = "1", status = TaskStatus.IN_PROGRESS
            ),
            updating = false, error = null, onDismiss = {}, onEdit = {}, onStatusChange = {}
        )
    }
}

@Preview(showBackground = true, name = "Editar tarefa")
@Composable
private fun EditTaskDialogPreview() {
    MaterialTheme {
        TaskEditorDialog(
            task = Task(id = "1", title = "Revisar navegação", description = "Conferir as rotas", projectId = "1", status = TaskStatus.TODO),
            saving = false, error = null, onDismiss = {}, onSave = { _, _ -> }
        )
    }
}

@Preview(showBackground = true, name = "Gerenciar usuários")
@Composable
private fun ProjectMembersDialogPreview() {
    val owner = JsonObject().apply { addProperty("_id", "user-1"); addProperty("name", "Rodrigo") }
    MaterialTheme {
        ProjectMembersDialog(
            state = ProjectsUiState(
                currentUserId = "user-1",
                selectedProject = Project(id = "1", name = "Solid Waffle", owner = owner, members = listOf(JsonPrimitive("user-1"), JsonPrimitive("user-2"))),
                availableUsers = listOf(
                    com.example.solidwaffleapp.data.model.Profile("user-1", "Rodrigo", "rodrigo@example.com", "local"),
                    com.example.solidwaffleapp.data.model.Profile("user-2", "Ana", "ana@example.com", "local"),
                    com.example.solidwaffleapp.data.model.Profile("user-3", "Bruno", "bruno@example.com", "local")
                )
            ), onDismiss = {}, onAdd = {}, onRemove = {}
        )
    }
}
