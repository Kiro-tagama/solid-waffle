package com.example.solidwaffleapp

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.solidwaffleapp.ui.screens.LoginScreen
import com.example.solidwaffleapp.ui.viewmodels.LoginViewModel

// Rotas da aplicação
sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Home : Screen("home")
}

@Composable
fun AppNavigation() {
    // Controlador de navegação
    val navController = rememberNavController()
    
    // ViewModel da tela de login
    val loginViewModel = LoginViewModel()

    // Configuração das rotas
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        // Tela de login
        composable(Screen.Login.route) {
            LoginScreen(
                state = loginViewModel.state.collectAsState().value,
                onLoginSuccess = {
                    // Navega para a tela principal após o login
                    navController.navigate(Screen.Home.route) {
                        // Remove a tela de login do stack de navegação
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onEvent = loginViewModel::onEvent
            )
        }

        // Tela principal (TODO: Implementar)
        composable(Screen.Home.route) {
            // TODO: Implementar tela principal
        }
    }
}