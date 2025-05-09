package com.example.solidwaffleapp.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

// Estado da tela de login
data class LoginState(
    val isLogin: Boolean = true,
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val loginSuccess: Boolean = false
)

// Eventos que podem ocorrer na tela de login
sealed class LoginEvent {
    data class NameChanged(val name: String) : LoginEvent()
    data class EmailChanged(val email: String) : LoginEvent()
    data class PasswordChanged(val password: String) : LoginEvent()
    object AltForm : LoginEvent()
    object LoginClicked : LoginEvent()
    object GoogleLoginClicked : LoginEvent()
}

@Preview(name = "LoginScreen Login")
@Composable
fun LoginScreenWithStatePreview() {
    val sampleState = LoginState(
        isLogin = true,
        name = "John Doe",
        email = "teste@example.com",
        password = "password123",
        isLoading = false,
        error = null
    )
    LoginScreen(
        state = sampleState,
        onLoginSuccess = {},
        onEvent = {}
    )
}
@Preview(name = "LoginScreen Register")
@Composable
fun LoginScreenRegisterWithStatePreview() {
    val sampleState = LoginState(
        isLogin = false,
        name = "John Doe",
        email = "teste@example.com",
        password = "password123",
        isLoading = false,
        error = null
    )
    LoginScreen(
        state = sampleState,
        onLoginSuccess = {},
        onEvent = {}
    )
}

@Composable
fun LoginScreen(
    state: LoginState,
    onLoginSuccess: () -> Unit,
    onEvent: (LoginEvent) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        // Column organiza os elementos verticalmente
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Título da tela
            Text(
                text = "Solid Waffle",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Campo de name
            if (!state.isLogin) {
                OutlinedTextField(
                    value = state.name,
                    onValueChange = { onEvent(LoginEvent.NameChanged(it)) },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = state.error != null,
                    enabled = !state.isLogin
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Campo de email
            OutlinedTextField(
                value = state.email,
                onValueChange = { onEvent(LoginEvent.EmailChanged(it)) },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = state.error != null,
                enabled = !state.isLogin
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Campo de senha
            OutlinedTextField(
                value = state.password,
                onValueChange = { onEvent(LoginEvent.PasswordChanged(it)) },
                label = { Text("Senha") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                isError = state.error != null,
                enabled = !state.isLogin
            )

            // Mensagem de erro
            if (state.error != null) {
                Text(
                    text = state.error,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Botão de login
            Button(
                onClick = { onEvent(LoginEvent.LoginClicked) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = !state.isLoading
            ) {
                if (state.isLoading) {
                    // Indicador de carregamento
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(if(state.isLogin)"Entrar" else "Registrar-se")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            
            // altern between login and register
            Row(
                modifier = Modifier.fillMaxWidth(), // Ocupa a largura máxima para que o alinhamento horizontal funcione
                horizontalArrangement = Arrangement.Center, // Centraliza horizontalmente o conteúdo da Row
                verticalAlignment = Alignment.CenterVertically // Centraliza verticalmente o conteúdo da Row
            ) {
                Text(text = if (state.isLogin) "Não tem uma conta? " else "Já tem uma conta? ")
                TextButton(
                    contentPadding = PaddingValues(2.dp),
                    onClick = { onEvent(LoginEvent.AltForm) },
                    enabled = !state.isLoading
                ) {
                    Text(text = if (state.isLogin) "Registre-se" else "Logar-se")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Botão de login com Google
            OutlinedButton(
                onClick = { onEvent(LoginEvent.GoogleLoginClicked) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = !state.isLoading
            ) {
                Text("Entrar com Google")
            }
        }
    }
}

