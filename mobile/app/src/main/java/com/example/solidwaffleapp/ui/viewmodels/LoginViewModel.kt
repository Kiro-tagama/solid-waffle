package com.example.solidwaffleapp.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.solidwaffleapp.ui.screens.LoginEvent
import com.example.solidwaffleapp.ui.screens.LoginState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {

    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()

    private val _navigationEvents = Channel<NavigationEvent>()
    val navigationEvents = _navigationEvents.receiveAsFlow()

    sealed class NavigationEvent {
        object NavigateToHome : NavigationEvent()
    }

    fun onEvent(event: LoginEvent) {
        when (event) {
            is LoginEvent.EmailChanged -> updateState { copy(email = event.email) }
            is LoginEvent.NameChanged -> updateState { copy(name = event.name) }
            is LoginEvent.PasswordChanged -> updateState { copy(password = event.password) }
            is LoginEvent.AltForm -> updateState { copy(isLogin = !isLogin) }
            is LoginEvent.LoginClicked -> login()
            is LoginEvent.GoogleLoginClicked -> loginWithGoogle()
        }
    }

    private fun updateState(transform: LoginState.() -> LoginState) {
        _state.update { it.transform() }
    }

    private suspend fun navigate(event: NavigationEvent) {
        _navigationEvents.send(event)
    }

    private fun login() {
        viewModelScope.launch {
            updateState { copy(isLoading = true, error = null) }

            runCatching {
                delay(1000)
                updateState { copy(loginSuccess = true) }
                navigate(NavigationEvent.NavigateToHome)
            }.onSuccess {
                updateState { copy(isLoading = false, error = null) }
            }.onFailure {
                updateState { copy(isLoading = false, error = it.message ?: "Erro ao fazer login") }
            }
        }
    }

    private fun loginWithGoogle() {
        viewModelScope.launch {
            updateState { copy(isLoading = true, error = null) }

            runCatching {
                delay(1000)
                throw Exception("Erro ao conectar com Google")
            }.onFailure {
                updateState { copy(isLoading = false, error = it.message ?: "Erro com Google") }
            }
        }
    }
}
