package com.example.solidwaffleapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.compose.ui.platform.LocalContext
import com.example.solidwaffleapp.data.model.Message
import com.example.solidwaffleapp.data.store.UserSessionStore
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
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack) { Text("Voltar") }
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
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.messages, key = { "${it.senderId}-${it.createdAt}" }) { message ->
                        ChatMessageBubble(message, ownMessage = message.senderId == state.userId)
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = onDraftChange,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Escreva uma mensagem") },
                    enabled = state.connected,
                    maxLines = 4
                )
                Button(onClick = onSend, enabled = state.connected && draft.isNotBlank()) { Text("Enviar") }
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(message: Message, ownMessage: Boolean) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (ownMessage) Alignment.End else Alignment.Start
    ) {
        Surface(color = if (ownMessage) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
            shape = MaterialTheme.shapes.medium) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                if (!ownMessage) Text(message.senderId, style = MaterialTheme.typography.labelSmall)
                Text(message.content, style = MaterialTheme.typography.bodyLarge)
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
