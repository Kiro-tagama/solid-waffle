package com.example.solidwaffleapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.solidwaffleapp.data.model.Project
import java.util.Date

@Preview(name = "HomeScreen")
@Composable
fun HomeScreenPreview() {
    HomeScreen()
}

@Composable
fun HomeScreen(navController: NavController? = null) {
    val mockProjects = listOf(
        Project(id = "1", name = "Projeto 1", ownerId = "Rodrigo", description = "Teste de WebSocket", tasks = listOf()),
        Project(id = "2", name = "Projeto 2", ownerId = "Ana", description = "App com Compose", tasks = listOf()),
        Project(id = "3", name = "Projeto 2", ownerId = "Ana", description = "App com Compose", tasks = listOf()),
        Project(id = "3",name = "Projeto 2", ownerId = "Ana", description = "App com Compose", tasks = listOf()),
        Project(id = "3",name = "Projeto 2", ownerId = "Ana", description = "App com Compose", tasks = listOf()),
        Project(id = "3",name = "Projeto 2", ownerId = "Ana", description = "App com Compose", tasks = listOf()),
        Project(id = "3",name = "Projeto 2", ownerId = "Ana", description = "App com Compose", tasks = listOf()),
        Project(id = "3",name = "Projeto 2", ownerId = "Ana", description = "App com Compose", tasks = listOf()),
        Project(id = "3",name = "Projeto 2", ownerId = "Ana", description = "App com Compose", tasks = listOf()),
        Project(id = "3",name = "Projeto 2", ownerId = "Ana", description = "App com Compose", tasks = listOf()),
        Project(id = "3",name = "Projeto 3", ownerId = "Carlos", description = "Chat em tempo real", tasks = listOf())
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
            verticalArrangement = Arrangement.SpaceAround) {
            Text(
                text = "Meus Projetos",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(mockProjects) { project ->
                    CardProject(
                        project = project, 
                        onClick = {
                            if (navController != null) {
                                navController.navigate("task/$it")
                            }
                        })
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            BottomAppBar {

            }

        }
    }
}

@Composable
fun CardProject(project: Project,onClick: (String) -> Unit = {}) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            //.border(
                //width = 0.0.dp,
                //shape = MaterialTheme.shapes.medium,
                //color = MaterialTheme.colorScheme.primary
            //)
            .clickable { onClick(project.id) }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = project.name, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            project.description?.let {
                Text(text = it, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "by: "+project.ownerId, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Preview
@Composable
fun CardProjectPreview() {
    val mockProject = Project(
        id = "1",
        name = "App de Mensagens",
        description = "Projeto com WebSocket e Compose",
        ownerId = "Rodrigo",
        tasks = listOf(),
        createdAt = Date()
    )

    CardProject(project = mockProject)
}
