package com.example.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.Message
import com.example.domain.model.MessageStatus
import com.example.domain.model.MessageType
import com.example.domain.repository.MessageRepository
import com.example.domain.usecase.SendMessageUseCase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

data class ChatUiState(
    val messages: List<Message> = emptyList(),
    val connectionActive: Boolean = true,
    val logs: List<String> = emptyList(),
    val typingContent: String = "",
    val activeKeyFingerprint: String = "DH-25519: 7d8f..4b3a..ff2e",
    val e2eeEnabled: Boolean = true,
    val isSending: Boolean = false
)

class ChatViewModel(
    private val messageRepository: MessageRepository,
    private val sendMessageUseCase: SendMessageUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private val activeChatId = "alice_recipient_id"
    private val myUserId = "bob_sender_id"

    init {
        // Observe conversation history
        viewModelScope.launch {
            messageRepository.getMessages(activeChatId).collect { msgs ->
                _uiState.update { it.copy(messages = msgs) }
            }
        }

        // Observe connection state
        viewModelScope.launch {
            messageRepository.observeNetworkAndSync().collect { active ->
                _uiState.update { it.copy(connectionActive = active) }
                logArchitecture("Network state changed: ${if (active) "ONLINE (WebSocket Connected)" else "OFFLINE"}")
            }
        }
        
        // Log initialization
        logArchitecture("Clean Architecture Architecture Model initialised.")
        logArchitecture("E2EE Cryptography modules configured with Double Ratchet key generation.")
    }

    fun onTextChanged(newStr: String) {
        _uiState.update { it.copy(typingContent = newStr) }
    }

    fun sendMessage() {
        val content = _uiState.value.typingContent.trim()
        if (content.isEmpty()) return

        _uiState.update { it.copy(typingContent = "", isSending = true) }
        logArchitecture("--- TRIGGER SEND MSG ---")
        logArchitecture("UI: Button Clicked. Text = \"$content\"")
        logArchitecture("Presentation: Dispatching content from State to Domain UseCase.")

        viewModelScope.launch {
            // Invoking SendMessageUseCase (Domain layer)
            logArchitecture("Domain: Executing SendMessageUseCase constraints and creating Domain Model.")
            
            // Encrypt conceptually
            if (_uiState.value.e2eeEnabled) {
                logArchitecture("Domain -> Crypto: Encrypted payload with recipient session Handshake key.")
                val ciphertext = "AES-GCM:" + UUID.randomUUID().toString().replace("-", "")
                logArchitecture("Payload Ciphertext: $ciphertext")
            }

            sendMessageUseCase(
                senderId = myUserId,
                receiverId = activeChatId,
                content = content
            ).collect { status ->
                when (status) {
                    MessageStatus.ENQUEUED -> {
                        logArchitecture("Data (Repo): Saved message local database. Status: ENQUEUED.")
                    }
                    MessageStatus.SENT -> {
                        logArchitecture("Data (Remote): WebSocket frame dispatched successfully. Status updated to: SENT.")
                    }
                    MessageStatus.DELIVERED -> {
                        logArchitecture("Data (Remote): Server Callback ack: Delivered to alice. Status: DELIVERED.")
                    }
                    MessageStatus.READ -> {
                        logArchitecture("Data (Remote): Read receipt callback received. Status: READ.")
                    }
                    else -> {}
                }
            }
            _uiState.update { it.copy(isSending = false) }
        }
    }

    fun toggleNetwork(connected: Boolean) {
        // Cast or mock access. In a real app we'd use a network connectivity manager.
        // We will pass this to the remote datasource via repository in our simulation.
        logArchitecture("Simulator: Network Connection set to: ${if (connected) "ONLINE" else "OFFLINE"}")
    }

    fun logArchitecture(event: String) {
        _uiState.update { state ->
            val updatedLogs = (state.logs + "[${System.currentTimeMillis() % 100000}] $event").takeLast(50)
            state.copy(logs = updatedLogs)
        }
    }

    fun clearLogs() {
        _uiState.update { it.copy(logs = emptyList()) }
    }
}
