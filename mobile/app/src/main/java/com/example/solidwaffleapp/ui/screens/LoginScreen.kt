package com.example.solidwaffleapp.ui.screens

import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import com.example.solidwaffleapp.ui.components.WaffleTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.solidwaffleapp.ui.components.WaffleButton
import com.example.solidwaffleapp.ui.components.WaffleOutlinedButton
import com.example.solidwaffleapp.ui.components.WaffleTextButton

data class LoginState(
    val isLogin: Boolean = true,
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val loginSuccess: Boolean = false
)

sealed class LoginEvent {
    data class NameChanged(val name: String) : LoginEvent()
    data class EmailChanged(val email: String) : LoginEvent()
    data class PasswordChanged(val password: String) : LoginEvent()
    data object AltForm : LoginEvent()
    data object LoginClicked : LoginEvent()
    data object GoogleLoginClicked : LoginEvent()
    data object GitHubLoginClicked : LoginEvent()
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

@Preview(name = "Login com erro")
@Composable
fun LoginScreenErrorPreview() {
    LoginScreen(
        state = LoginState(isLogin = true, email = "email-inválido", error = "Não foi possível entrar. Verifique seus dados."),
        onLoginSuccess = {}, onEvent = {}
    )
}

@Preview(name = "Cadastro carregando")
@Composable
fun RegisterLoadingPreview() {
    LoginScreen(
        state = LoginState(isLogin = false, name = "Rodrigo Silva", email = "rodrigo@example.com", password = "senha123", isLoading = true),
        onLoginSuccess = {}, onEvent = {}
    )
}

@Composable
fun LoginScreen(
    state: LoginState,
    onLoginSuccess: () -> Unit,
    onEvent: (LoginEvent) -> Unit
) {
    val validEmail = Patterns.EMAIL_ADDRESS.matcher(state.email.trim()).matches()
    val validName = state.name.trim().length >= 3
    val validPassword = state.password.length >= 3
    val canSubmit = !state.isLoading && validEmail &&
        (state.isLogin || (validName && validPassword))

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Solid Waffle", style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(32.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (!state.isLogin) {
                    WaffleTextField(
                        value = state.name,
                        onValueChange = { onEvent(LoginEvent.NameChanged(it)) },
                        label = { Text("Nome") }, modifier = Modifier.fillMaxWidth(),
                        singleLine = true, enabled = !state.isLoading,
                        isError = state.error != null || (state.name.isNotEmpty() && !validName),
                        supportingText = if (state.name.isNotEmpty() && !validName) {
                            { Text("O nome deve ter pelo menos 3 caracteres.") }
                        } else null
                    )
                }

                WaffleTextField(
                    value = state.email,
                    onValueChange = { onEvent(LoginEvent.EmailChanged(it)) },
                    label = { Text("Email") }, modifier = Modifier.fillMaxWidth(),
                    singleLine = true, enabled = !state.isLoading,
                    isError = state.error != null || (state.email.isNotEmpty() && !validEmail),
                    supportingText = if (state.email.isNotEmpty() && !validEmail) {
                        { Text("Digite um email válido.") }
                    } else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )
                WaffleTextField(
                    value = state.password,
                    onValueChange = { onEvent(LoginEvent.PasswordChanged(it)) },
                    label = { Text("Senha") }, modifier = Modifier.fillMaxWidth(),
                    singleLine = true, enabled = !state.isLoading,
                    isError = state.error != null || (!state.isLogin && state.password.isNotEmpty() && !validPassword),
                    supportingText = if (!state.isLogin && state.password.isNotEmpty() && !validPassword) {
                        { Text("A senha deve ter pelo menos 3 caracteres.") }
                    } else null,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )

                state.error?.let {
                    Text(
                        it, color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    )
                }
                Spacer(Modifier.height(12.dp))
                WaffleButton(
                    onClick = { onEvent(LoginEvent.LoginClicked) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    enabled = canSubmit
                ) {
                    if (state.isLoading) CircularProgressIndicator(
                        Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary
                    ) else Text(if (state.isLogin) "Entrar" else "Criar conta")
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (state.isLogin) "Não tem uma conta?" else "Já tem uma conta?")
                    WaffleTextButton(
                        onClick = { onEvent(LoginEvent.AltForm) },
                        enabled = !state.isLoading
                    ) {
                        Text(if (state.isLogin) "Registre-se" else "Entrar")
                    }
                }

                HorizontalDivider(thickness = 2.dp)
                Spacer(Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    WaffleOutlinedButton(
                        onClick = { onEvent(LoginEvent.GoogleLoginClicked) },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        enabled = !state.isLoading
                    ) {
                        Text("Entrar com Google")
                    }

                    WaffleOutlinedButton(
                        onClick = { onEvent(LoginEvent.GitHubLoginClicked) },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        enabled = !state.isLoading
                    ) {
                        Text("Entrar com GitHub")
                    }
                }
            }
        }
    }
}
