package com.example.data.datasource

import com.example.data.model.MessageEntity
import com.example.domain.model.MessageStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class MockMessageRemoteDataSource : MessageRemoteDataSource {
    private val isConnected = MutableStateFlow(true)
    private val receipts = MutableSharedFlow<Pair<String, String>>()
    private val scope = CoroutineScope(Dispatchers.Default)

    // Simulate switching network state in Sandbox
    fun setConnected(connected: Boolean) {
        isConnected.value = connected
    }

    override fun connect() {
        isConnected.value = true
    }

    override fun disconnect() {
        isConnected.value = false
    }

    override suspend fun sendMessage(messageEntity: MessageEntity): Boolean {
        if (!isConnected.value) return false
        
        // Simulate WebSocket transit delays in transmitting the encrypted message
        scope.launch {
            delay(1000)
            receipts.emit(messageEntity.id to MessageStatus.SENT.name)
            
            delay(1500)
            receipts.emit(messageEntity.id to MessageStatus.DELIVERED.name)
            
            delay(1500)
            receipts.emit(messageEntity.id to MessageStatus.READ.name)
        }
        return true
    }

    override fun observeMessageReceipts(): Flow<Pair<String, String>> = receipts

    override fun observeConnectionState(): Flow<Boolean> = isConnected
}
