package com.example.solidwaffleapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.compose.ui.platform.LocalContext
import com.example.solidwaffleapp.data.model.Message
import com.example.solidwaffleapp.data.store.UserSessionStore
import com.example.solidwaffleapp.ui.components.WaffleButton
import com.example.solidwaffleapp.ui.components.WaffleTextButton
import com.example.solidwaffleapp.ui.viewmodels.ChatUiState
import com.example.solidwaffleapp.ui.viewmodels.ChatViewModel

@Composable
fun ChatScreen(projectId: String, projectName: String, navController: NavController) {
    val context = LocalContext.current
    val chatViewModel: ChatViewModel = viewModel(
        key = "chat-$projectId",
        factory = ChatViewModel.Factory(projectId, UserSessionStore(context))
    )
    val state by chatViewModel.state.collectAsState()
    var draft by remember { mutableStateOf("") }
    ChatScreenContent(
        projectName = projectName,
        state = state,
        draft = draft,
        onDraftChange = { draft = it },
        onSend = { chatViewModel.sendMessage(draft); draft = "" },
        onBack = { navController.popBackStack() }
    )
}

@Composable
private fun ChatScreenContent(
    projectName: String,
    state: ChatUiState,
    draft: String,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
    onBack: () -> Unit
) {
    val listState = rememberLazyListState()
    val clipboard = LocalClipboardManager.current
    var selectedMessageKey by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(state.messages.size, state.loading) {
        if (!state.loading && state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.lastIndex)
        }
    }
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().imePadding().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                WaffleTextButton(onClick = onBack) { Text("Voltar") }
                Column(Modifier.weight(1f)) {
                    Text(projectName, style = MaterialTheme.typography.titleLarge)
                    Text(
                        if (state.connected) "Conectado" else "Desconectado",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (state.connected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                }
            }
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(vertical = 8.dp)) }
            when {
                state.loading -> Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) { CircularProgressIndicator() }
                state.messages.isEmpty() -> Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text("Ainda não há mensagens neste projeto.")
                }
                else -> LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    state = listState,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.messages, key = { "${it.senderId}-${it.createdAt}" }) { message ->
                        val ownMessage = message.senderId == state.userId
                        val messageKey = "${message.senderId}-${message.createdAt}"
                        ChatMessageBubble(
                            message = message,
                            senderName = state.senderNames[message.senderId] ?: if (ownMessage) state.userName else "Usuário",
                            ownMessage = ownMessage,
                            selected = selectedMessageKey == messageKey,
                            onLongPress = { selectedMessageKey = messageKey },
                            onCopy = {
                                clipboard.setText(AnnotatedString(message.content))
                                selectedMessageKey = null
                            },
                            onDismissSelection = { selectedMessageKey = null }
                        )
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WaffleTextField(
                    value = draft,
                    onValueChange = onDraftChange,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Escreva uma mensagem") },
                    enabled = state.connected,
                    maxLines = 4
                )
                WaffleButton(onClick = onSend, enabled = state.connected && draft.isNotBlank()) { Text("Enviar") }
            }
        }
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun ChatMessageBubble(
    message: Message,
    senderName: String,
    ownMessage: Boolean,
    selected: Boolean = false,
    onLongPress: () -> Unit = {},
    onCopy: () -> Unit = {},
    onDismissSelection: () -> Unit = {}
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (ownMessage) Alignment.End else Alignment.Start
    ) {
        Surface(
            modifier = Modifier.combinedClickable(onClick = {}, onLongClick = onLongPress),
            color = if (selected) MaterialTheme.colorScheme.tertiaryContainer
                else if (ownMessage) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceVariant,
            shape = MaterialTheme.shapes.medium
        ) {
            Box {
                Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text(senderName, style = MaterialTheme.typography.labelSmall)
                    Text(message.content, style = MaterialTheme.typography.bodyLarge)
                }
                DropdownMenu(expanded = selected, onDismissRequest = onDismissSelection) {
                    DropdownMenuItem(text = { Text("Copiar texto") }, onClick = onCopy)
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Chat do projeto")
@Composable
private fun ChatScreenPreview() {
    MaterialTheme {
        ChatScreenContent(
            projectName = "Solid Waffle",
            state = ChatUiState(
                messages = listOf(
                    Message(senderId = "user-2", content = "Já revisei a tela de projetos.", projectId = "project-1", createdAt = "2026-12-28T12:00:00Z"),
                    Message(senderId = "user-1", content = "Ótimo! Vou integrar o chat agora.", projectId = "project-1", createdAt = "2026-12-28T12:01:00Z")
                ),
                userId = "user-1",
                userName = "Rodrigo",
                senderNames = mapOf("user-1" to "Rodrigo", "user-2" to "Ana"),
                connected = true,
                loading = false
            ),
            draft = "",
            onDraftChange = {},
            onSend = {},
            onBack = {}
        )
    }
}

@Preview(showBackground = true, name = "Chat vazio e desconectado")
@Composable
private fun EmptyChatPreview() {
    MaterialTheme {
        ChatScreenContent(
            projectName = "Solid Waffle", state = ChatUiState(connected = false, loading = false), draft = "",
            onDraftChange = {}, onSend = {}, onBack = {}
        )
    }
}

@Preview(showBackground = true, name = "Chat carregando")
@Composable
private fun LoadingChatPreview() {
    MaterialTheme {
        ChatScreenContent(
            projectName = "Solid Waffle", state = ChatUiState(loading = true), draft = "",
            onDraftChange = {}, onSend = {}, onBack = {}
        )
    }
}

@Preview(showBackground = true, name = "Chat com erro")
@Composable
private fun ChatErrorPreview() {
    MaterialTheme {
        ChatScreenContent(
            projectName = "Solid Waffle",
            state = ChatUiState(connected = false, loading = false, error = "Não foi possível conectar ao chat."),
            draft = "", onDraftChange = {}, onSend = {}, onBack = {}
        )
    }
}

@Preview(showBackground = true, name = "Mensagem do chat")
@Composable
private fun ChatBubblePreview() {
    MaterialTheme {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ChatMessageBubble(Message(senderId = "user-2", content = "A tarefa foi concluída.", projectId = "1", createdAt = "2026-12-28T12:00:00Z"), senderName = "Ana", ownMessage = false)
            ChatMessageBubble(Message(senderId = "user-1", content = "Ótimo, obrigado!", projectId = "1", createdAt = "2026-12-28T12:01:00Z"), senderName = "Rodrigo", ownMessage = true)
        }
    }
}
