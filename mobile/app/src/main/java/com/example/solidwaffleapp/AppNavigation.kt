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
import com.example.solidwaffleapp.ui.screens.ChatScreen
import com.example.solidwaffleapp.ui.viewmodels.AuthViewModel
import com.example.solidwaffleapp.ui.viewmodels.authViewModelFactory
import com.example.solidwaffleapp.data.api.ApiClient
import com.example.solidwaffleapp.data.repository.ProjectRepository
import com.example.solidwaffleapp.data.store.UserSessionStore
import com.example.solidwaffleapp.ui.viewmodels.ProjectsViewModel
import com.example.solidwaffleapp.data.trace.AppTrace
import kotlinx.coroutines.delay

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Home : Screen("home")
    data object Profile : Screen("profile")
    data object Task : Screen("task/{projectId}")
    data object Chat : Screen("chat/{projectId}")
}

@Composable
fun AppNavigation(navController: NavHostController = rememberNavController()) {
    val context = LocalContext.current
    val authViewModel: AuthViewModel = viewModel(factory = authViewModelFactory(context))
    val projectsViewModel: ProjectsViewModel = viewModel(
        factory = ProjectsViewModel.Factory(
            ProjectRepository(
                ApiClient.projectService,
                ApiClient.taskService,
                ApiClient.userService,
                ApiClient.notificationService,
                UserSessionStore(context)
            )
        )
    )
    val loginState by authViewModel.state.collectAsState()
    val profile by authViewModel.profile.collectAsState()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val showScaffold = currentRoute != Screen.Login.route && currentRoute != Screen.Task.route && currentRoute != Screen.Chat.route

    LaunchedEffect(currentRoute) {
        currentRoute?.let { AppTrace.event("navigation", "route=$it") }
    }

    LaunchedEffect(projectsViewModel, profile?.id) {
        if (profile != null) {
            while (true) {
                projectsViewModel.loadNotifications()
                delay(30_000)
            }
        }
    }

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
            composable(Screen.Home.route) { HomeScreen(navController, projectsViewModel) }
            composable(Screen.Profile.route) {
                ProfileScreen(authViewModel, projectsViewModel) { authViewModel.logout() }
            }
            composable(Screen.Task.route) { entry ->
                val projectId = entry.arguments?.getString("projectId").orEmpty()
                TaskSreen(
                    projectId = projectId,
                    viewModel = projectsViewModel,
                    navController = navController,
                    onOpenChat = { navController.navigate("chat/$projectId") }
                )
            }
            composable(Screen.Chat.route) { entry ->
                val projectId = entry.arguments?.getString("projectId").orEmpty()
                val projectName = projectsViewModel.state.collectAsState().value.selectedProject?.name
                    ?: "Chat do projeto"
                ChatScreen(projectId, projectName, navController)
            }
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
