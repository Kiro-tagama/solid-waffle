package com.example.solidwaffleapp.data.repository

import com.example.solidwaffleapp.data.api.UserApiService
import com.example.solidwaffleapp.data.model.LoginRequest
import com.example.solidwaffleapp.data.model.Profile
import com.example.solidwaffleapp.data.model.ProfileUpdateRequest
import com.example.solidwaffleapp.data.model.RegisterRequest
import com.example.solidwaffleapp.data.store.UserSessionStore
import retrofit2.HttpException

class AuthRepository(
    private val api: UserApiService,
    private val sessionStore: UserSessionStore
) {
    val profile = sessionStore.profile

    suspend fun login(email: String, password: String): Profile {
        val response = api.login(LoginRequest(email, password))
        sessionStore.save(response.token, response.user)
        return response.user
    }

    suspend fun register(name: String, email: String, password: String): Profile {
        val response = api.register(RegisterRequest(name, email, password))
        sessionStore.save(response.token, response.user)
        return response.user
    }

    suspend fun refreshProfile(): Profile {
        val token = sessionStore.token() ?: error("Sessão não encontrada. Entre novamente.")
        return api.getProfile("Bearer $token").also { profile ->
            sessionStore.save(token, profile)
        }
    }

    suspend fun updateProfile(name: String, email: String): Profile {
        val token = sessionStore.token() ?: error("Sessão não encontrada. Entre novamente.")
        return api.updateProfile("Bearer $token", ProfileUpdateRequest(name, email)).also { profile ->
            sessionStore.save(token, profile)
        }
    }

    suspend fun logout() = sessionStore.clear()

    suspend fun hasSession(): Boolean = sessionStore.token() != null

    fun messageFor(error: Throwable): String = when ((error as? HttpException)?.code()) {
        400 -> "Confira os dados informados."
        401 -> "Email ou senha inválidos."
        409 -> "Já existe uma conta com esse email."
        else -> error.message ?: "Não foi possível concluir a operação. Tente novamente."
    }
}
