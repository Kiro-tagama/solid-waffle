package com.example.solidwaffleapp

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.solidwaffleapp.ui.screens.HomeScreen
import com.example.solidwaffleapp.ui.screens.LoginScreen
import com.example.solidwaffleapp.ui.screens.ProfileScreen
import com.example.solidwaffleapp.ui.screens.TaskSreen
import com.example.solidwaffleapp.ui.viewmodels.AuthViewModel
import com.example.solidwaffleapp.ui.viewmodels.authViewModelFactory

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Home : Screen("home")
    data object Profile : Screen("profile")
    data object Task : Screen("task/{projectId}")
}

@Composable
fun AppNavigation(navController: NavHostController = rememberNavController()) {
    val context = LocalContext.current
    val authViewModel: AuthViewModel = viewModel(factory = authViewModelFactory(context))
    val loginState by authViewModel.state.collectAsState()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val showScaffold = currentRoute != Screen.Login.route && currentRoute != Screen.Task.route

    LaunchedEffect(authViewModel, navController) {
        authViewModel.navigationEvents.collect { event ->
            when (event) {
                AuthViewModel.NavigationEvent.NavigateToHome -> navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                    launchSingleTop = true
                }
                AuthViewModel.NavigationEvent.NavigateToLogin -> navController.navigate(Screen.Login.route) {
                    popUpTo(Screen.Home.route) { inclusive = true }
                    launchSingleTop = true
                }
                AuthViewModel.NavigationEvent.OpenOAuth -> {
                    // Handle OAuth redirect - navigate to login screen to show OAuth buttons
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
        }
    }

    Scaffold(bottomBar = {
        if (showScaffold) NavigationBar(navController, currentRoute)
    }) { innerPadding ->
        NavHost(navController, startDestination = Screen.Login.route,
            modifier = Modifier.padding(innerPadding)) {
            composable(Screen.Login.route) {
                LoginScreen(state = loginState, onEvent = authViewModel::onEvent, onLoginSuccess = { })
            }
            composable(Screen.Home.route) { HomeScreen(navController) }
            composable(Screen.Profile.route) {
                ProfileScreen(authViewModel) { authViewModel.logout() }
            }
            composable(Screen.Task.route) { TaskSreen() }
        }
    }
}

@Composable
private fun NavigationBar(navController: NavHostController, currentRoute: String?) {
    data class Item(val title: String, val icon: ImageVector, val route: String)
    val items = listOf(
        Item("Início", Icons.Filled.Home, Screen.Home.route),
        Item("Perfil", Icons.Filled.Person, Screen.Profile.route)
    )
    BottomAppBar {
        items.forEach { item ->
            IconButton(
                onClick = {
                    if (currentRoute != item.route) navController.navigate(item.route) {
                        launchSingleTop = true
                    }
                }, modifier = Modifier.weight(1f)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center) {
                    Icon(item.icon, contentDescription = item.title,
                        tint = if (currentRoute == item.route) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(item.title, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}
