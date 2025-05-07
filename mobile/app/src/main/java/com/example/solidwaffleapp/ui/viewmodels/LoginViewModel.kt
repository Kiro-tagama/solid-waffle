package com.example.solidwaffleapp.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.solidwaffleapp.ui.screens.LoginEvent
import com.example.solidwaffleapp.ui.screens.LoginState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {
    // Estado privado que pode ser modificado apenas dentro do ViewModel
    private val _state = MutableStateFlow(LoginState())
    
    // Estado público que pode ser observado pela UI
    val state: StateFlow<LoginState> = _state.asStateFlow()

    // Função para lidar com eventos da UI
    fun onEvent(event: LoginEvent) {
        when (event) {
            is LoginEvent.EmailChanged -> {
                _state.update { it.copy(email = event.email) }
            }
            is LoginEvent.PasswordChanged -> {
                _state.update { it.copy(password = event.password) }
            }
            is LoginEvent.LoginClicked -> {
                login()
            }
            is LoginEvent.GoogleLoginClicked -> {
                loginWithGoogle()
            }
        }
    }

    // Função para fazer login com email e senha
    private fun login() {
        viewModelScope.launch {
            try {
                // Atualiza o estado para mostrar o loading
                _state.update { it.copy(isLoading = true, error = null) }

                // TODO: Implementar chamada à API de login
                // Por enquanto, apenas simula um delay
                kotlinx.coroutines.delay(1000)

                // Simula um erro para teste
                throw Exception("Credenciais inválidas")

            } catch (e: Exception) {
                // Em caso de erro, atualiza o estado com a mensagem de erro
                _state.update { 
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Erro ao fazer login"
                    )
                }
            }
        }
    }

    // Função para fazer login com Google
    private fun loginWithGoogle() {
        viewModelScope.launch {
            try {
                _state.update { it.copy(isLoading = true, error = null) }

                // TODO: Implementar autenticação com Google
                kotlinx.coroutines.delay(1000)

                // Simula um erro para teste
                throw Exception("Erro ao conectar com Google")

            } catch (e: Exception) {
                _state.update { 
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Erro ao fazer login com Google"
                    )
                }
            }
        }
    }
} 