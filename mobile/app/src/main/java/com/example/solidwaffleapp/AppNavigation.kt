package com.example.solidwaffleapp

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.solidwaffleapp.ui.screens.HomeScreen
import com.example.solidwaffleapp.ui.screens.LoginScreen
import com.example.solidwaffleapp.ui.screens.TaskSreen
import com.example.solidwaffleapp.ui.viewmodels.LoginViewModel

// Rotas da aplicação
sealed class Screen(val route: String) {
    object LoginScreen : Screen("login")
    object HomeScreen : Screen("home")
    object TaskScreen : Screen("task/{projectId}")
}

@Composable
fun AppNavigation(navController: NavHostController = rememberNavController()) {
    val loginViewModel: LoginViewModel = viewModel()
    val loginState by loginViewModel.state.collectAsState()

    // Observar a rota atual
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = currentBackStackEntry?.destination?.route

    // Rotas que não devem mostrar o Scaffold
    val showScaffold = currentDestination !in listOf(
        Screen.LoginScreen.route,
        Screen.TaskScreen.route
    )

    LaunchedEffect(Unit) {
        loginViewModel.navigationEvents.collect { event ->
            when (event) {
                is LoginViewModel.NavigationEvent.NavigateToHome -> {
                    navController.navigate(Screen.HomeScreen.route) {
                        popUpTo(Screen.LoginScreen.route) { inclusive = true }
                    }
                }
            }
        }
    }

    Scaffold(
        bottomBar = { if (showScaffold) NavigatioBar() }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.LoginScreen.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.LoginScreen.route) {
                LoginScreen(
                    state = loginState,
                    onLoginSuccess = {
                        navController.navigate(Screen.HomeScreen.route) {
                            popUpTo(Screen.LoginScreen.route) { inclusive = true }
                        }
                    },
                    onEvent = loginViewModel::onEvent
                )
            }
            composable(Screen.HomeScreen.route) {
                HomeScreen(navController)
            }
            composable(Screen.TaskScreen.route) {
                TaskSreen()
            }
        }
    }
}

@Composable
fun NavigatioBar(){
    data class BottomNavItem(
        val title: String,
        val icon: ImageVector,
        val route: String
    )
    val navList = listOf(
        BottomNavItem("Notifications", Icons.Filled.Notifications, Screen.TaskScreen.route),
        //BottomNavItem("Home", Icons.Filled.Home, Screen.HomeScreen.route),
        BottomNavItem("Profile", Icons.Filled.Person, Screen.LoginScreen.route)
    )
    BottomAppBar(
        actions = {
            navList.forEach{ item ->
                IconButton(onClick = {item.route}, modifier = Modifier.weight(1f)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.title
                        )
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    )
}

@Preview
@Composable
fun AppNavigationPreview() {
    AppNavigation()
}

@Preview
@Composable
fun NavigatioBarPreview() {
    NavigatioBar()
}
