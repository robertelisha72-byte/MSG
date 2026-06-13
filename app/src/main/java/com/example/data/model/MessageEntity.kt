package com.example.data.model

import com.example.domain.model.Message
import com.example.domain.model.MessageStatus
import com.example.domain.model.MessageType

/**
 * Message database entity used for local Room / SQLCipher cache storage.
 */
data class MessageEntity(
    val id: String,
    val senderId: String,
    val receiverId: String,
    val content: String, // Stored encrypted in the local database or secured via SQLCipher
    val timestamp: Long,
    val status: String,
    val type: String,
    val mediaUrl: String?,
    val localFilePath: String?,
    val isEncrypted: Boolean
) {
    fun toDomain(): Message {
        return Message(
            id = id,
            senderId = senderId,
            receiverId = receiverId,
            content = content,
            timestamp = timestamp,
            status = try { MessageStatus.valueOf(status) } catch (e: Exception) { MessageStatus.FAILED },
            type = try { MessageType.valueOf(type) } catch (e: Exception) { MessageType.TEXT },
            mediaUrl = mediaUrl,
            localFilePath = localFilePath,
            isEncrypted = isEncrypted
        )
    }

    companion object {
        fun fromDomain(message: Message): MessageEntity {
            return MessageEntity(
                id = message.id,
                senderId = message.senderId,
                receiverId = message.receiverId,
                content = message.content,
                timestamp = message.timestamp,
                status = message.status.name,
                type = message.type.name,
                mediaUrl = message.mediaUrl,
                localFilePath = message.localFilePath,
                isEncrypted = message.isEncrypted
            )
        }
    }
}
