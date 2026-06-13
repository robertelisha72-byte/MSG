package com.example.data.datasource

import com.example.data.model.MessageEntity
import kotlinx.coroutines.flow.Flow

interface MessageRemoteDataSource {
    /**
     * Connects to real-time sync server (gRPC/WebSockets).
     */
    fun connect()
    
    /**
     * Closes session connection.
     */
    fun disconnect()

    /**
     * Dispatches encrypted payload over WebSocket channel.
     */
    suspend fun sendMessage(messageEntity: MessageEntity): Boolean

    /**
     * Listens for push message delivery and read confirmations.
     */
    fun observeMessageReceipts(): Flow<Pair<String, String>> // ID to status mapping (e.g. DELIVERED, READ)

    /**
     * Listens for connection state to handle automatic offline flush queues.
     */
    fun observeConnectionState(): Flow<Boolean>
}
