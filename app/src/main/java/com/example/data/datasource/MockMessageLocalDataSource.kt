package com.example.data.datasource

import com.example.data.model.MessageEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.util.concurrent.ConcurrentHashMap

class MockMessageLocalDataSource : MessageLocalDataSource {
    private val database = ConcurrentHashMap<String, MessageEntity>()
    private val dbUpdates = MutableStateFlow<Map<String, MessageEntity>>(emptyMap())

    override fun getMessages(chatId: String): Flow<List<MessageEntity>> {
        return dbUpdates.map { map ->
            map.values.filter { it.senderId == chatId || it.receiverId == chatId }
                .sortedBy { it.timestamp }
        }
    }

    override suspend fun saveMessage(messageEntity: MessageEntity) {
        database[messageEntity.id] = messageEntity
        dbUpdates.value = HashMap(database)
    }

    override suspend fun updateMessageStatus(id: String, status: String) {
        database[id]?.let { existing ->
            database[id] = existing.copy(status = status)
            dbUpdates.value = HashMap(database)
        }
    }

    override suspend fun getPendingMessages(): List<MessageEntity> {
        return database.values.filter { it.status == "ENQUEUED" }.sortedBy { it.timestamp }
    }

    override suspend fun deleteMessage(id: String) {
        database.remove(id)
        dbUpdates.value = HashMap(database)
    }
}
