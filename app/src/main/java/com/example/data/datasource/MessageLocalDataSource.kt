package com.example.data.datasource

import com.example.data.model.MessageEntity
import kotlinx.coroutines.flow.Flow

interface MessageLocalDataSource {
    fun getMessages(chatId: String): Flow<List<MessageEntity>>
    suspend fun saveMessage(messageEntity: MessageEntity)
    suspend fun updateMessageStatus(id: String, status: String)
    suspend fun getPendingMessages(): List<MessageEntity>
    suspend fun deleteMessage(id: String)
}
