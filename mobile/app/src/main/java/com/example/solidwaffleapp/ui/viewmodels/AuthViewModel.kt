package com.example.solidwaffleapp.ui.viewmodels

import android.content.Intent
import android.net.Uri
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.solidwaffleapp.data.api.ApiConfig
import com.example.solidwaffleapp.data.repository.AuthRepository
import com.example.solidwaffleapp.data.api.ApiClient
import com.example.solidwaffleapp.data.model.Profile
import com.example.solidwaffleapp.data.model.AuthResponse
import com.example.solidwaffleapp.data.store.UserSessionStore
import com.example.solidwaffleapp.data.trace.AppTrace
import com.example.solidwaffleapp.ui.screens.LoginEvent
import com.example.solidwaffleapp.ui.screens.LoginState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()
    val profile: StateFlow<Profile?> = repository.profile.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), null
    )

    private val navigationChannel = Channel<NavigationEvent>(Channel.BUFFERED)
    val navigationEvents = navigationChannel.receiveAsFlow()

    init {
        viewModelScope.launch {
            if (repository.hasSession()) {
                runCatching { repository.refreshProfile() }
                    .onSuccess { navigationChannel.send(NavigationEvent.NavigateToHome) }
                    .onFailure { error ->
                        if (error is retrofit2.HttpException && error.code() == 401) {
                            repository.logout()
                        } else {
                            navigationChannel.send(NavigationEvent.NavigateToHome)
                        }
                    }
            }
        }
    }

    sealed class NavigationEvent {
        data object NavigateToHome : NavigationEvent()
        data object NavigateToLogin : NavigationEvent()
        data object OpenOAuth : NavigationEvent()
    }

    fun onEvent(event: LoginEvent) {
        AppTrace.event("auth", "event=${event.javaClass.simpleName}")
        when (event) {
            is LoginEvent.EmailChanged -> _state.update { it.copy(email = event.email, error = null) }
            is LoginEvent.NameChanged -> _state.update { it.copy(name = event.name, error = null) }
            is LoginEvent.PasswordChanged -> _state.update { it.copy(password = event.password, error = null) }
            is LoginEvent.AltForm -> _state.update { it.copy(isLogin = !it.isLogin, error = null) }
            is LoginEvent.LoginClicked -> authenticate()
            is LoginEvent.GoogleLoginClicked -> startGoogleOAuth()
            is LoginEvent.GitHubLoginClicked -> _state.update {
                it.copy(error = "Login com Github ainda não está disponível no aplicativo.")
            }
        }
    }

    private fun startGoogleOAuth() {
        // Navigate to the Google OAuth endpoint
        // The backend /auth/google will redirect to Google's consent screen
        // After user approves, Google will redirect back to /auth/google/callback
        // which returns { token, user } via Passport.js
        viewModelScope.launch {
            navigationChannel.send(NavigationEvent.OpenOAuth)
        }
    }

    fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        // Handle the result from the OAuth activity
        if (data != null) {
            val uri = data.data
            if (uri != null) {
                handleOAuthCallback(uri)
            }
        }
    }

    fun handleOAuthCallback(uri: Uri) {
        // The backend /auth/google/callback returns { token, user }
        // when Google OAuth redirect completes
        val code = uri.getQueryParameter("code")
        if (code != null) {
            viewModelScope.launch {
                _state.update { it.copy(isLoading = true, error = null) }
                runCatching {
                    repository.refreshProfile()
                }.onSuccess { profile ->
                    // If profile was fetched successfully with an OAuth token
                    if (profile.provider != "local") {
                        _state.update { it.copy(isLoading = false, loginSuccess = true) }
                        navigationChannel.send(NavigationEvent.NavigateToHome)
                    } else {
                        _state.update { it.copy(isLoading = false, error = "Login OAuth incompleto.") }
                    }
                }.onFailure { error ->
                    _state.update { it.copy(isLoading = false, error = repository.messageFor(error)) }
                }
            }
        } else {
            // No authorization code in URL - check if we have a stored session
            viewModelScope.launch {
                _state.update { it.copy(isLoading = true, error = null) }
                runCatching {
                    repository.refreshProfile()
                }.onSuccess { profile ->
                    if (profile.provider != "local" && profile.id != null) {
                        _state.update { it.copy(isLoading = false, loginSuccess = true) }
                        navigationChannel.send(NavigationEvent.NavigateToHome)
                    } else {
                        _state.update { it.copy(isLoading = false, error = "Código de autenticação não recebido.") }
                    }
                }.onFailure { error ->
                    _state.update { it.copy(isLoading = false, error = repository.messageFor(error)) }
                }
            }
        }
    }

    private val _profileLoading = MutableStateFlow(false)
    val profileLoading = _profileLoading.asStateFlow()
    private val _profileError = MutableStateFlow<String?>(null)
    val profileError = _profileError.asStateFlow()
    private val _profileSaving = MutableStateFlow(false)
    val profileSaving = _profileSaving.asStateFlow()
    private val _profileSaveComplete = MutableStateFlow(false)
    val profileSaveComplete = _profileSaveComplete.asStateFlow()

    private fun authenticate() {
        val form = _state.value
        if (form.email.isBlank() || form.password.isBlank() || (!form.isLogin && form.name.isBlank())) {
            _state.update { it.copy(error = "Preencha todos os campos.") }
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(form.email.trim()).matches()) {
            _state.update { it.copy(error = "Digite um email válido.") }
            return
        }
        if (!form.isLogin && form.name.trim().length < 3) {
            _state.update { it.copy(error = "O nome deve ter pelo menos 3 caracteres.") }
            return
        }
        if (!form.isLogin && form.password.length < 3) {
            _state.update { it.copy(error = "A senha deve ter pelo menos 3 caracteres.") }
            return
        }
        viewModelScope.launch {
            AppTrace.event("auth", if (form.isLogin) "login started" else "registration started")
            _state.update { it.copy(isLoading = true, error = null) }
            runCatching {
                if (form.isLogin) repository.login(form.email.trim(), form.password)
                else repository.register(form.name.trim(), form.email.trim(), form.password)
            }.onSuccess {
                AppTrace.event("auth", if (form.isLogin) "login succeeded" else "registration succeeded")
                _state.update { it.copy(isLoading = false, loginSuccess = true) }
                navigationChannel.send(NavigationEvent.NavigateToHome)
            }.onFailure { error ->
                AppTrace.event("auth", "authentication failed type=${error.javaClass.simpleName}")
                _state.update { it.copy(isLoading = false, error = repository.messageFor(error)) }
            }
        }
    }

    fun refreshProfile() {
        viewModelScope.launch {
            _profileLoading.value = true
            _profileError.value = null
            runCatching { repository.refreshProfile() }
                .onFailure { _profileError.value = repository.messageFor(it) }
            _profileLoading.value = false
        }
    }

    fun updateProfile(name: String, email: String) {
        val cleanName = name.trim()
        val cleanEmail = email.trim()
        if (cleanName.length < 3) {
            _profileError.value = "O nome deve ter pelo menos 3 caracteres."
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            _profileError.value = "Digite um email válido."
            return
        }
        viewModelScope.launch {
            _profileSaving.value = true
            _profileError.value = null
            _profileSaveComplete.value = false
            runCatching { repository.updateProfile(cleanName, cleanEmail) }
                .onSuccess {
                    _profileSaving.value = false
                    _profileSaveComplete.value = true
                }
                .onFailure {
                    _profileSaving.value = false
                    _profileError.value = repository.messageFor(it)
                }
        }
    }

    fun clearProfileSaveState() {
        _profileSaveComplete.value = false
        _profileError.value = null
    }

    fun logout() {
        viewModelScope.launch {
            AppTrace.event("auth", "logout started")
            repository.logout()
            AppTrace.event("auth", "logout completed")
            navigationChannel.send(NavigationEvent.NavigateToLogin)
        }
    }

    class Factory(private val repository: AuthRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(AuthViewModel::class.java))
            return AuthViewModel(repository) as T
        }
    }
}

fun authViewModelFactory(context: android.content.Context) = AuthViewModel.Factory(
    AuthRepository(ApiClient.userService, UserSessionStore(context))
)
