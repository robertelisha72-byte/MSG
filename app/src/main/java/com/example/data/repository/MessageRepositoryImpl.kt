package com.example.data.repository

import com.example.data.datasource.MessageLocalDataSource
import com.example.data.datasource.MessageRemoteDataSource
import com.example.data.model.MessageEntity
import com.example.domain.model.Message
import com.example.domain.model.MessageStatus
import com.example.domain.repository.MessageRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MessageRepositoryImpl(
    private val localDataSource: MessageLocalDataSource,
    private val remoteDataSource: MessageRemoteDataSource,
    private val externalScope: CoroutineScope = CoroutineScope(Dispatchers.IO)
) : MessageRepository {

    init {
        // Automatically monitor message receipts from server to update local db status (Delivered, Read)
        externalScope.launch {
            remoteDataSource.observeMessageReceipts().collect { (messageId, status) ->
                localDataSource.updateMessageStatus(messageId, status)
            }
        }

        // Automatically trigger sync when websocket makes a successful connection
        externalScope.launch {
            remoteDataSource.observeConnectionState().collect { isConnected ->
                if (isConnected) {
                    syncPendingMessages()
                }
            }
        }
    }

    override fun sendMessage(message: Message): Flow<MessageStatus> = flow {
        // 1. Map to local DB Entity
        val entity = MessageEntity.fromDomain(message.copy(status = MessageStatus.ENQUEUED))

        // 2. Persist in local storage (Room database)
        localDataSource.saveMessage(entity)
        emit(MessageStatus.ENQUEUED)

        // 3. Try to transmit via WebSocket if online.
        val success = remoteDataSource.sendMessage(entity)
        if (success) {
            localDataSource.updateMessageStatus(message.id, MessageStatus.SENT.name)
            emit(MessageStatus.SENT)
        } else {
            // Safe in queue-outbox, wait for reconnect sync
            emit(MessageStatus.ENQUEUED)
        }
    }

    override fun getMessages(chatId: String): Flow<List<Message>> {
        return localDataSource.getMessages(chatId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun syncPendingMessages() {
        val pending = localDataSource.getPendingMessages()
        for (msgEntity in pending) {
            val success = remoteDataSource.sendMessage(msgEntity)
            if (success) {
                localDataSource.updateMessageStatus(msgEntity.id, MessageStatus.SENT.name)
            }
        }
    }

    override fun observeNetworkAndSync(): Flow<Boolean> {
        return remoteDataSource.observeConnectionState()
    }
}
