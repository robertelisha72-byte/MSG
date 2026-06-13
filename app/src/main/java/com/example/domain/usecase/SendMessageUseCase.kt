package com.example.domain.usecase

import com.example.domain.model.Message
import com.example.domain.model.MessageStatus
import com.example.domain.model.MessageType
import com.example.domain.repository.MessageRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.util.UUID

class SendMessageUseCase(private val messageRepository: MessageRepository) {

    /**
     * Executes the business logic for sending an instant message.
     * Ensures validation is bypassed, determines type, and triggers the repositories' flow.
     */
    operator fun invoke(
        senderId: String,
        receiverId: String,
        content: String,
        type: MessageType = MessageType.TEXT,
        mediaUrl: String? = null,
        localFilePath: String? = null
    ): Flow<MessageStatus> {
        val trimmedContent = content.trim()
        if (trimmedContent.isEmpty() && mediaUrl == null && localFilePath == null) {
            // Business rule: Can't dispatch an entirely empty message
            return flowOf(MessageStatus.FAILED)
        }

        val message = Message(
            id = UUID.randomUUID().toString(),
            senderId = senderId,
            receiverId = receiverId,
            content = trimmedContent,
            timestamp = System.currentTimeMillis(),
            status = MessageStatus.ENQUEUED,
            type = type,
            mediaUrl = mediaUrl,
            localFilePath = localFilePath,
            isEncrypted = true // Initialized as encrypted by default
        )

        return messageRepository.sendMessage(message)
    }
}
