package com.example.solidwaffleapp.ui.screens

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.example.solidwaffleapp.data.store.contextStore

@Composable
fun HomeScreen(navController: NavController) {
    val isLoggedIn: Boolean = false

    Text("Tela de Projetos")
    Text("logado: " + if (isLoggedIn) "true" else "false")
}