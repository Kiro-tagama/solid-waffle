package com.example.solidwaffleapp.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.solidwaffleapp.data.api.ApiClient
import com.example.solidwaffleapp.data.api.ApiConfig
import com.example.solidwaffleapp.data.model.Message
import com.example.solidwaffleapp.data.store.UserSessionStore
import com.example.solidwaffleapp.data.trace.AppTrace
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class ChatUiState(
    val messages: List<Message> = emptyList(),
    val userId: String? = null,
    val userName: String = "",
    val senderNames: Map<String, String> = emptyMap(),
    val connected: Boolean = false,
    val loading: Boolean = true,
    val error: String? = null
)

class ChatViewModel(
    private val projectId: String,
    private val sessions: UserSessionStore
) : ViewModel() {
    private val gson = Gson()
    private val client = OkHttpClient()
    private var socket: WebSocket? = null
    private var authToken: String? = null
    private val _state = MutableStateFlow(ChatUiState())
    val state = _state.asStateFlow()
    private var reconnectJob: Job? = null
    private var reconnectAttempts = 0
    private var isCleared = false

    init {
        viewModelScope.launch {
            val profile = sessions.profile.first()
            if (profile == null) {
                _state.update { it.copy(loading = false, error = "Entre novamente para abrir o chat.") }
                return@launch
            }
            authToken = sessions.token()
            _state.update {
                it.copy(userId = profile.id, userName = profile.name, senderNames = mapOf(profile.id to profile.name))
            }
            connect()
            authToken?.let { token ->
                runCatching {
                    ApiClient.userService.getUsers("Bearer $token", emptyMap()).users
                        .associate { user -> user.id to user.name }
                }.onSuccess { names ->
                    _state.update { it.copy(senderNames = names + (profile.id to profile.name)) }
                }
            }
        }
    }

    private fun connect() {
        val request = Request.Builder().url(ApiConfig.CHAT_WS_URL).build()
        socket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                AppTrace.event("chat", "websocket connected")
                reconnectAttempts = 0
                _state.update { it.copy(connected = true, loading = false, error = null) }
                webSocket.send(gson.toJson(mapOf(
                    "type" to "request_history",
                    "projectId" to projectId,
                    "token" to authToken
                )))
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                runCatching { gson.fromJson(text, JsonObject::class.java) }
                    .onSuccess { json -> handleServerMessage(json) }
                    .onFailure { _state.update { state -> state.copy(error = "Não foi possível ler uma mensagem do chat.") } }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                AppTrace.event("chat", "websocket failed type=${t.javaClass.simpleName}")
                reconnect()
                _state.update { it.copy(connected = false, loading = false, error = t.message ?: "Não foi possível conectar ao chat.") }
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                _state.update { it.copy(connected = false) }
                reconnect()
            }
        })
    }

    private fun reconnect() {
        if (isCleared || reconnectJob?.isActive == true) return
        val delayMs = minOf(30_000L, 1_000L shl reconnectAttempts.coerceAtMost(5))
        reconnectAttempts++
        reconnectJob = viewModelScope.launch {
            delay(delayMs)
            if (!isCleared) connect()
        }
    }

    private fun handleServerMessage(json: JsonObject) {
        when (json.get("type")?.asString) {
            "room_history" -> {
                val project = json.get("project")?.asString
                if (project != null && project != projectId) return
                val messages = json.getAsJsonArray("messages")?.mapNotNull { element ->
                    runCatching { gson.fromJson(element, Message::class.java) }.getOrNull()
                }.orEmpty()
                _state.update { it.copy(messages = messages, loading = false) }
            }
            "chat" -> {
                val message = runCatching { gson.fromJson(json, Message::class.java) }.getOrNull() ?: return
                if (message.projectId == projectId) appendMessage(message)
            }
            "error" -> _state.update { it.copy(error = json.get("message")?.asString ?: "Erro no chat.") }
        }
    }

    fun sendMessage(text: String) {
        val content = text.trim()
        val senderId = _state.value.userId ?: return
        if (content.isEmpty()) return
        val createdAt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
            .apply { timeZone = TimeZone.getTimeZone("UTC") }.format(Date())
        val message = Message(senderId = senderId, content = content, projectId = projectId, createdAt = createdAt)
        if (socket?.send(gson.toJson(mapOf("type" to "chat", "senderId" to message.senderId,
                "content" to message.content, "projectId" to message.projectId, "createdAt" to message.createdAt))) != true) {
            _state.update { it.copy(error = "A mensagem não foi enviada. Verifique a conexão e tente novamente.") }
            return
        }
        AppTrace.event("chat", "message sent chars=${content.length}")
        appendMessage(message)
        _state.update { it.copy(error = null) }
    }

    private fun appendMessage(message: Message) {
        _state.update { current ->
            if (current.messages.any { it.senderId == message.senderId && it.createdAt == message.createdAt }) current
            else current.copy(messages = current.messages + message)
        }
    }

    override fun onCleared() {
        isCleared = true
        reconnectJob?.cancel()
        socket?.close(1000, "Chat fechado")
        client.dispatcher.executorService.shutdown()
        super.onCleared()
    }

    class Factory(private val projectId: String, private val sessions: UserSessionStore) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(ChatViewModel::class.java))
            return ChatViewModel(projectId, sessions) as T
        }
    }
}
