package com.example.solidwaffleapp.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.solidwaffleapp.data.model.Task
import com.example.solidwaffleapp.data.model.TaskStatus
import kotlinx.coroutines.launch

@Preview(name = "TaskSreen")
@Composable
fun TaskSreenPreview() {
    TaskSreen()
}

@Composable
fun TaskSreen() {
    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabs = listOf("A Fazer", "Em Progresso", "Concluídas")

    val currentStatus = when (selectedTabIndex) {
        0 -> TaskStatus.TODO
        1 -> TaskStatus.IN_PROGRESS
        else -> TaskStatus.DONE
    }

    val mockTasks = listOf(
        Task("1", "Implementar login", "Usar Firebase Auth", "1", "", TaskStatus.TODO),
        Task("2", "Criar tela home", "Com navegação", "1", "", TaskStatus.IN_PROGRESS),
        Task("3", "Testar API", "Cobrir 100%", "1", "", TaskStatus.DONE),
        Task("4", "Refatorar código", "Melhorar legibilidade", "1", "", TaskStatus.TODO),
        Task("5", "Criar layout", "Material 3", "1", "", TaskStatus.IN_PROGRESS)
    )

    val filteredTasks = mockTasks.filter { it.status == currentStatus }

    Box(modifier = Modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Text(
                    text = "Tela de Tarefas",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(16.dp)
                )

                TabRow(selectedTabIndex = selectedTabIndex) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTabIndex == index,
                            onClick = { selectedTabIndex = index },
                            text = { Text(title) }
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    items(filteredTasks) { task ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = task.title,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = task.description,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }

        // Este ChatBottomSheet agora está fora da Surface/Column e será sobreposto corretamente
        ChatBottomSheet()
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatBottomSheet() {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()
    val isSheetOpen = sheetState.isVisible

    Box(modifier = Modifier.fillMaxSize()) {

        // Botão flutuante para abrir o chat
        FloatingActionButton(
            onClick = { coroutineScope.launch { sheetState.show() } },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(imageVector = Icons.Filled.MailOutline, contentDescription = "Abrir Chat")
        }

        // ModalBottomSheet só aparece quando está visível
        if (isSheetOpen) {
            ModalBottomSheet(
                onDismissRequest = {
                    coroutineScope.launch { sheetState.hide() }
                },
                sheetState = sheetState
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text("Chat", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Aqui virá a conversa...")
                    // LazyColumn e TextField entram aqui
                }
            }
        }
    }
}

@Preview
@Composable
fun ChatBottomSheetPreview() {
    ChatBottomSheet()
}

