package com.example.domain.repository

import com.example.domain.model.Message
import com.example.domain.model.MessageStatus
import kotlinx.coroutines.flow.Flow

interface MessageRepository {
    /**
     * Sends a message to a recipient. 
     * In an E2EE, offline-first application, this involves:
     * 1. Encrypting the payload with the receiver's ratchet keys.
     * 2. Storing the message locally in the offline cache.
     * 3. Placing the message in the outbound sync queue.
     * 4. Sending it via WebSocket/gRPC if online, otherwise waiting for reconnection.
     * Returns a [Flow] emit progress statuses (ENQUEUED, SENT, DELIVERED, READ).
     */
    fun sendMessage(message: Message): Flow<MessageStatus>

    /**
     * Retrieves messages for a specific conversation.
     */
    fun getMessages(chatId: String): Flow<List<Message>>

    /**
     * Attempts to synchronize and transmit any pending messages in the queue.
     */
    suspend fun syncPendingMessages()

    /**
     * Observes network changes to trigger sync.
     */
    fun observeNetworkAndSync(): Flow<Boolean>
}
